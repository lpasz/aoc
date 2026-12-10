(ns core
  (:require [clojure.pprint :as pp]
            [clojure.set :as set]
            [clojure.java.io :as io]
            [clojure.string :as str])
  (:import java.security.MessageDigest
           java.math.BigInteger))

(defmacro then
  ([fun value] `(~fun ~value))
  ([args body value] `((fn ~args ~body) ~value)))

(defmacro tap
  ([fun value] `(do (~fun ~value) ~value))
  ([args body value] `(do ((fn ~args ~body) ~value) ~value)))

(defn inc-range
  ([n] (range (inc n)))
  ([n m] (range n (inc m))))

(defn file-exists? [filename]
  (.exists (io/as-file filename)))

(defn ns-input [curr-ns file]
  (str "./assets/"
       (-> curr-ns (ns-name) (str) (str/replace "-test" "") (str/replace "." "/"))
       "/"
       file))

(defn ns-year-day [curr-ns]
  (let [[year day] (re-seq #"\d{2}" (str (ns-name curr-ns)))]
    [year day]))

(defmacro get-input [file]
  `(do (str/trim (slurp (ns-input ~*ns* ~file)))))

(defmacro put-input [file content]
  `(let [path# (ns-input ~*ns* ~file)]
     (io/make-parents path#)
     (spit path# ~content)))

(defmacro get-raw [file]
  `(do (slurp (ns-input ~*ns* ~file))))

(def alphabet (->> (inc-range (int \a) (int \z))
                   (map char)
                   (apply str)))

(defn neg-idx
  "Clojure does not have -1 indexes, so we create a helper function for that"
  ([coll] (neg-idx coll 1))
  ([coll idx] (rem (- (count coll) idx) (count coll))))

(defn get-neg-idx
  "Clojure does not have negative indexes, so we get the reverse idx and "
  ([coll] (coll (neg-idx coll)))
  ([coll idx] (coll (neg-idx coll idx))))

(defn get<> [coll idx]
  (if (neg? idx)
    (get-neg-idx coll idx)
    (get coll idx)))

(defn returns
  "Retuns a function that returns the given value, useful in some situations"
  [n] (fn [_] n))

(defn inc-remap-with-wrap
  "Given an order collection returns a map with the remap from one value to the next.
  The last value wraps to the first and returns a carry of 1.
  To better understand, take a look at aoc15/day11"
  [ord-coll]
  (->> (cycle ord-coll)
       (partition 2 1)
       (take (count ord-coll))
       (map-indexed (fn [idx [from to]]
                      [from [(if (= idx (neg-idx ord-coll)) 1 0) to]]))
       (into {})))

(defn inc-with-remap
  "Increment 1 on the last position of a vector. 
  Needs a function that tells what is incremented to. 
  The function must return [0 next-val] or [carry next-val].
  If carry is bigger than 1, we jump to next (previous) index and increment it instead"
  [coll inc-remap-with-wrap]
  (loop [idx 1
         incr 1
         coll coll]
    (if (zero? incr)
      coll
      (let [[carry incr-val] (inc-remap-with-wrap (get-neg-idx coll idx))]
        (recur (+ idx carry)
               carry
               (update coll (neg-idx coll idx) (returns incr-val)))))))

(defn md5 [s]
  (let [algorithm (MessageDigest/getInstance "MD5")
        raw (.digest algorithm (.getBytes s))]
    (format "%032x" (BigInteger. 1 raw))))

(defn remove-at [idx coll]
  (into (subvec coll 0 idx) (subvec coll (inc idx))))

(defn fnvec
  "create a function that receives a coll/vector and
  returns a vector with first fn applied to first elem, second to second

   example:
   ((fnvec inc dec core/parse-int) [0 3 \"3\"]) #=> [1 2 3]"
  [& funs]
  (fn [args] (mapv (fn [fun args] (fun args)) funs args)))

(defn next-position
  "Given x y points, and it's velocities vx vy gives the next position.
   It will wrap if hit the borders of size-x and size-y"
  [[x y vx vy] [size-x size-y]]
  (let [[nx ny] [(+ x vx) (+ y vy)]
        nx (cond (< nx 0) (+ nx size-x)
                 (> nx (dec size-x)) (rem nx size-x)
                 :else nx)
        ny (cond (< ny 0) (+ ny size-y)
                 (> ny (dec size-y)) (rem ny size-y)
                 :else ny)]
    [nx ny]))

(defn map-value [fun coll]
  (map (fn [[key value]] [key (fun value)]) coll))

(defn map-key [fun coll]
  (map (fn [[key value]] [(fun key) value]) coll))

(defn filter-by-key [fun coll]
  (filter (fn [[key _]] (fun key)) coll))

(defn filter-by-value [fun coll]
  (filter (fn [[_ value]] (fun value)) coll))

(defn max-by [fun coll]
  (->> coll
       (sort-by fun >)
       (first)))

(defn min-by [fun coll]
  (->> coll
       (sort-by fun <)
       (first)))

(defn up
  ([pos] (up pos 1))
  ([[x, y] n] [x, (- y  n)]))

(defn down
  ([pos] (down pos 1))
  ([[x, y] n] [x, (+ y  n)]))

(defn left
  ([pos] (left pos 1))
  ([[x, y] n] [(- x  n), y]))

(defn right
  ([pos] (right pos 1))
  ([[x, y] n] [(+ x  n), y]))

(defn move
  ([dir coord] (move dir coord 1))
  ([dir coord step]
   (case dir
     :up (up coord step)
     :down (down coord step)
     :left (left coord step)
     :right (right coord step)
     :<- (left coord step)
     :-> (right coord step))))

(def oposite-dirs {:up :down
                   :down :up
                   :left :right
                   :right :left
                   :<- :->
                   :-> :<-})

(defn oposite-dir [dir]
  (oposite-dirs dir))

(defn flatten-once [coll]
  (mapcat identity coll))

(defn queue
  "Build a FIFO queue. Each argument becomes one element; collections are not spliced."
  [& itm]
  (into clojure.lang.PersistentQueue/EMPTY itm))

(defn parse-int
  "Either parse the string to int, or return nil"
  [int]
  (try (Integer/parseInt int)
       (catch Exception _ nil)))

(defn around [[x y]]
  (->> [[-1 -1]  [0 -1] [+1 -1]
        [-1  0]         [+1  0]
        [-1 +1]  [0 +1] [+1 +1]]
       (map (fn [[a b]] [(+ x a) (+ y b)]))))

(defn up-down-left-right [[x y]]
  [[x (dec y)]
   [x (inc y)]
   [(dec x) y]
   [(inc x) y]])

(defn euclidean-distance [[x1 y1] [x2 y2]]
  (+ (abs (- x2 x1)) (abs (- y2 y1))))

(defn euclidean-distance-3d [[x1 y1 z1] [x2 y2 z2]]
  (Math/sqrt (+ (Math/pow (- x1 x2) 2)
                (Math/pow (- y1 y2) 2)
                (Math/pow (- z1 z2) 2))))

(defn diagonals [[x y]]
  [[(inc x) (dec y)]
   [(inc x) (inc y)]
   [(dec x) (inc y)]
   [(dec x) (dec y)]])

(defn x [[x y] len]
  (let [rng (range 0 (inc len))]
    [(map (fn [n] [(+ x n) (+ y n)]) rng)
     (map (fn [n] [(- x n) (- y n)]) rng)
     (map (fn [n] [(+ x n) (- y n)]) rng)
     (map (fn [n] [(- x n) (+ y n)]) rng)]))

(defn cross [[x y] len]
  (let [rng (range 0 (inc len))]
    [(map (fn [n] [(+ x n) y]) rng)
     (map (fn [n] [(- x n) y]) rng)
     (map (fn [n] [x (+ y n)]) rng)
     (map (fn [n] [x (- y n)]) rng)]))

(defn cross-and-x [coord len]
  (concat (x coord len) (cross coord len)))

(defn movements [moves]
  (->> (re-seq #"[<>^v]" moves)
       (map #(case %
               \^ :up "^" :up
               \v :down "v" :down
               \< :<- "<" :<-
               \> :-> ">" :->))))

(defn directions [[x y]]
  {:up   [x (dec y)]
   :down [x (inc y)]
   :<-   [(dec x) y]
   :->   [(inc x) y]})

(defn insp
  ([v] (pp/pprint v) v)
  ([id v] (pp/pprint {id v}) v))

(defn find-matrix-coord-of [mtx value]
  (->> mtx
       (filter-by-value #(= % value))
       (ffirst)))

(defn to-matrix
  ([input] (to-matrix input identity identity))
  ([input line-parse item-parse]
   (->> (if (string? input)
          (str/split-lines input)
          input)
        (map-indexed (fn [idy line] (->> line line-parse (map-indexed (fn [idx c] [[idx idy] (item-parse c)])))))
        (flatten-once)
        (into (sorted-map)))))

(defn cartesian-product [colls]
  (if (empty? colls)
    '(())
    (for [more (cartesian-product (rest colls))
          x (first colls)]
      (cons x more))))

(defn print-matrix [mtx]
  (println "")
  (->> (if (sorted? mtx)
         mtx
         (into (sorted-map) mtx))
       (group-by (comp second first))
       (into (sorted-map))
       (then [sor]
             (doseq [[_ lines] sor]
               (println (reduce str "" (map second lines))))))
  mtx)

(defn one? [n] (= 1 n))

(defn third [coll] (nth coll 2))

(defn hex->long
  "Converts number from hex to long"
  [n]
  (read-string (str "16r" n)))

(defn transpose [matrix]
  (apply map vector matrix))

(defn remove-first [pred coll]
  (lazy-seq
   (when (seq coll)
     (let [[y & ys] coll]
       (if (pred y)
         ys
         (cons y (remove-first pred ys)))))))

(defn reject [pred coll]
  (filter #(not (pred %)) coll))

(defn rejectv [pred coll]
  (filterv #(not (pred %)) coll))

(defn sum [coll]
  (reduce + coll))

(defn product [coll]
  (reduce * coll))

(defn shoelaces-formula-area
  "We are using the polygon version.
   See more: https://en.wikipedia.org/wiki/Shoelace_formula"
  [polygon-points]
  (->> polygon-points
       (partition 2 1)
       (map (fn [[[x1 y1] [x2 y2]]] (* (+ y1 y2) (- x1 x2))))
       (sum)
       (then [n] (quot n 2))
       (abs)))

(defn pick-theorem-internal-points
  "Normaly used to find the area, since we found the area with shoelace, we are using it to get the number of internal points.
   See more: https://en.wikipedia.org/wiki/Pick%27s_theorem"
  [area polygon-points-cnt]
  (- area (- (quot polygon-points-cnt 2) 1)))

(defn revert-map
  ([m] (revert-map m []))
  ([m type]
   (reduce (fn [acc [k vs]]
             (reduce (fn [acc v]
                       (if (acc v)
                         (update acc v #(conj % k))
                         (assoc acc v (into type [k]))))
                     acc
                     vs))
           {}
           m)))

(defn partition-while [pred-prev-curr coll]
  (loop [coll coll
         previous nil
         c []
         result []]
    (if (empty? coll)
      result
      (cond (nil? previous) (recur (rest coll) (first coll) (conj c (first coll)) result)
            (pred-prev-curr previous (first coll)) (recur (rest coll) (first coll) (conj c (first coll)) result)
            :else (recur (rest coll) (first coll) [(first coll)] (conj result c))))))

(defn weighted-graph?
  "True when g has the shape {node {neighbour weight}}.

  Example:
    (weighted-graph? {:a {:b 2} :b {:a 2}}) ;=> true
    (weighted-graph? {:a #{:b}})            ;=> false"
  [g]
  (and (map? g)
       (every? (fn [[_ nbrs]] (map? nbrs)) g)))

(defn ensure-weighted-graph
  "Return g when it is a weighted graph, otherwise throw ex-info.

  Use this at the boundary where a graph is built or accepted, so the
  rest of the algorithm can assume {node {neighbour weight}}."
  [g]
  (if (weighted-graph? g)
    g
    (throw (ex-info "Expected weighted graph {node {neighbour weight}}"
                    {:graph g}))))

(def neg-inf Double/NEGATIVE_INFINITY)

(defn update-costs-longest [g costs unvisited curr]
  (let [curr-cost (get costs curr)]
    (reduce-kv
     (fn [c nbr nbr-cost]
       (if (unvisited nbr)
         (update-in c [nbr] max (+ curr-cost nbr-cost))
         c))
     costs
     (get g curr))))

(defn dijkstra-longest
  "Longest-path costs from src using a max version of Dijkstra's loop.

  g must be a weighted graph: {node {neighbour weight}}.
  This is only reliable on DAGs or graphs where the greedy max choice is
  valid; the general longest simple path problem is NP-hard.

  Example:
    (dijkstra-longest {:a {:b 2 :c 1}
                       :b {:c 3}
                       :c {}}
                      :a)
    ;;=> {:a 0, :b 2, :c 5}"
  ([g src]
   (dijkstra-longest g src nil))
  ([g src dst]
   (ensure-weighted-graph g)
   (loop [costs (assoc (zipmap (keys g) (repeat neg-inf)) src 0)
          curr src
          unvisited (disj (apply hash-set (keys g)) src)]
     (cond
       (= curr dst) (select-keys costs [dst])

       (or (empty? unvisited) (= neg-inf (get costs curr))) costs

       :else (let [next-costs (update-costs-longest g costs unvisited curr)
                   next-node (apply max-key next-costs unvisited)]
               (recur next-costs next-node (disj unvisited next-node)))))))

(def inf Double/POSITIVE_INFINITY)

(defn update-costs-shortest
  [g costs unvisited curr]
  (let [curr-cost (get costs curr)]
    (reduce-kv
     (fn [c nbr nbr-cost]
       (if (unvisited nbr)
         (update-in c [nbr] min (+ curr-cost nbr-cost))
         c))
     costs
     (get g curr))))

(defn dijkstra-shortest
  "Shortest-path costs from src using Dijkstra's algorithm.

  g must be a weighted graph: {node {neighbour weight}}.
  Weights must be non-negative. The result maps each reachable node to
  its minimum cost; unreachable nodes keep the initial infinity value.
  With dst, returns the costs computed so far when dst is reached.

  Example:
    (dijkstra-shortest {:a {:b 2 :c 10}
                        :b {:a 2 :c 3}
                        :c {:a 10 :b 3}}
                       :a)
    ;;=> {:a 0, :b 2, :c 5}"
  ([g src]
   (dijkstra-shortest g src nil))
  ([g src dst]
   (ensure-weighted-graph g)
   (loop [costs (assoc (zipmap (keys g) (repeat inf)) src 0)
          curr src
          unvisited (disj (apply hash-set (keys g)) src)]
     (cond
       (= curr dst) costs

       (or (empty? unvisited) (= inf (get costs curr))) costs

       :else
       (let [next-costs (update-costs-shortest g costs unvisited curr)
             next-node (apply min-key next-costs unvisited)]
         (recur next-costs next-node (disj unvisited next-node)))))))

(defn rotations [coll]
  (let [cnt (count coll)
        rng (range 0 cnt)]
    (->> rng
         (map #(take cnt (drop % (cycle coll)))))))

(defn intersect [line1 line2]
  (let [div (- (:slope  line2) (:slope  line1))]
    (if (zero? div)
      nil
      (let [x (/ (- (:offset line1) (:offset line2)) div)
            y (+ (* (:slope line1) x)
                 (:offset line1))]
        [x y]))))

(defn compute-line
  [[x1 y1] [x2 y2]]
  (when-not (zero? (- x2 x1))
    (let [m (/ (- y2 y1)
               (- x2 x1))]
      {:slope  m
       :offset (- y1 (* m x1))})))

(defn compute-point-for-x [[x1 y1] slope x]
  [x (+ (* slope (- x x1)) y1)])

(defn unique-combinations [coll1 coll2]
  (->> (for [a coll1
             b coll2
             :when (not= a b)]
         #{a b})
       (set)
       (map #(into [] %))))

(defn- pivot-matrix
  "Make matrix diagonal only with 1"
  [mtx]
  (let [size (count mtx)]
    (->> (range 0 size)
         (reduce (fn [acc i]
                   (let [row (get acc i)
                         value (get row i)]
                     (assoc acc i (mapv #(/ % value) row))))
                 mtx))))

(defn gaussian-elimination
  "Make the gaussian elimination proccess"
  [mtx]
  (let [size (count mtx)]
    (->> (range 0 (dec size))
         (reduce (fn [acc i]
                   (->> (range (inc i) size)
                        (reduce (fn [acc j]
                                  (let [curr-row (get acc i)
                                        next-row (get acc j)
                                        curr-value  (get curr-row i)
                                        next-value (get next-row i)
                                        div (/ next-value curr-value)
                                        result (->> (interleave curr-row next-row)
                                                    (partition 2)
                                                    (mapv (fn [[currv nextv]]
                                                            (- nextv (* currv div)))))]

                                    (assoc acc j result)))
                                acc)))
                 mtx))))

(defn back-substitute-triangule
  "Back solve the triangule with the newly found values"
  [mtx]
  (let [size (count mtx)]
    (->> (range 1 size)
         (reverse)
         (reduce (fn [acc i]
                   (->> (range 0 i)
                        (reverse)
                        (reduce (fn [acc j]
                                  (let [curr-row (get acc i)
                                        prev-row (get acc j)
                                        curr-value  (get curr-row i)
                                        prev-value (get prev-row i)
                                        div (if (zero? curr-value)
                                              0
                                              (/ prev-value curr-value))
                                        result (->> (interleave curr-row prev-row)
                                                    (partition 2)
                                                    (mapv (fn [[currv prevv]]
                                                            (- prevv (* currv div)))))]
                                    (assoc acc j result)))
                                acc)))
                 mtx))))

(defn inverse-matrix [mtx]
  (->> (pivot-matrix (vec mtx))
       (gaussian-elimination)
       (pivot-matrix)
       (back-substitute-triangule)
       (transpose)
       (last)))

(defn extract-numbers [text]
  (->> (re-seq #"-?\d+" text)
       (map parse-long)))

(defn extract-natural-numbers [text]
  (->> (re-seq #"\d+" text)
       (map parse-long)))

(defn matrix-to-graph
  ([mtx] (matrix-to-graph mtx #{\.}))
  ([mtx valid?]
   (->> mtx
        (filter #(valid? (second %)))
        (keys)
        (map (fn [coord] [coord (up-down-left-right coord)]))
        (map (fn [[coord ncoords]] [coord (filter #(valid? (mtx %)) ncoords)]))
        (map (fn [[coord ncoords]] [coord (map (fn [coord] [coord 1]) ncoords)]))
        (map (fn [[coord ncoords]] [coord (into (sorted-map) ncoords)]))
        (into (sorted-map)))))

(defn matrix-values-to-graph
  [mtx valid?]
  (->> mtx
       (filter #(valid? (second %)))
       (keys)
       (map (fn [coord] [(mtx coord) (filter valid? (map mtx (up-down-left-right coord)))]))
       (map (fn [[coord ncoords]] [coord (map (fn [coord] [coord 1]) ncoords)]))
       (map (fn [[coord ncoords]] [coord (into (sorted-map) ncoords)]))
       (into (sorted-map))))

(defn matrix-to-unweighted-graph
  ([mtx] (matrix-to-unweighted-graph mtx (returns true)))
  ([mtx valid?]
   (->> mtx
        (filter #(valid? (second %)))
        (keys)
        (map (fn [coord] [coord (set (filter #(valid? (mtx %)) (up-down-left-right coord)))]))
        (into (sorted-map)))))

(defn unweighted-graph?
  "True when g has the shape {node #{neighbours}}.

  Example:
    (unweighted-graph? {:a #{:b} :b #{:a}}) ;=> true
    (unweighted-graph? {:a {:b 1}})          ;=> false"
  [g]
  (and (map? g)
       (every? (fn [[_ nbrs]] (set? nbrs)) g)))

(defn ensure-unweighted-graph
  "Return g when it is an unweighted graph, otherwise throw ex-info.

  Use this at the parsing or construction boundary so later BFS calls
  can assume {node #{neighbours}}."
  [g]
  (if (unweighted-graph? g)
    g
    (throw (ex-info "Expected unweighted graph {node #{neighbours}}"
                    {:graph g}))))

(defn unweighted-graph-distances
  "Shortest distances from start-at in an unweighted graph.

  g must be {node #{neighbours}}. BFS marks nodes visited when they are
  enqueued, so each node is queued once and its first distance is final.
  Returns {node distance} for every reachable node, with start-at at 0.

  Example:
    (unweighted-graph-distances {:a #{:b}
                                 :b #{:a :c}
                                 :c #{:b}}
                                :a)
    ;;=> {:a 0, :b 1, :c 2}"
  [g start-at]
  (loop [distances {start-at 0}
         q (queue [start-at 0])]
    (if (empty? q)
      distances
      (let [[id dist] (peek q)
            tail (pop q)
            next-dist (inc dist)
            nexts (reject distances (g id))]
        (recur (reduce #(assoc %1 %2 next-dist) distances nexts)
               (->> nexts
                    (map #(vector % next-dist))
                    (apply conj tail)))))))

(defn create-matrix [x y value]
  (into (sorted-map)
        (for [x (range 0 x) y (range 0 y)]
          [[x y] value])))

(defn add-to-matrix
  ([mtx points value]
   (add-to-matrix mtx (map #(vector % value) points)))
  ([mtx points-and-values]
   (reduce (fn [acc [[x y] value]]
             (assoc acc [x y] value)) mtx points-and-values)))

(defn unseen? [path node]
  (not-any? #{node} path))

(defn step-factory [parent last-insertion cost heur dest]
  (fn [insertion-idx node]
    {:parent parent
     :node node
     :entered (+ last-insertion (inc insertion-idx))
     :cost (+ (:cost parent) (cost (:node parent) node) (heur node dest))}))

(defn rpath [{:keys [node parent]}]
  (lazy-seq
   (cons node (when parent (rpath parent)))))

(defn cmp-step [step-a step-b]
  (let [cmp (compare (:cost step-a) (:cost step-b))]
    (if (zero? cmp)
      (compare (:entered step-a) (:entered step-b))
      cmp)))

(defn next-a*-path [graph dest adjacent f-cost f-heur]
  (when-let [{:keys [node] :as current} (first adjacent)]
    (let [path (rpath current)
          adjacent' (disj adjacent current)] ;; "pop" the current node
      (if (= node dest)
        [(reverse path), adjacent']
        (let [last-idx (or (:entered (last adjacent')) 0)
              factory (step-factory current last-idx f-cost f-heur dest)
              xform (comp (filter (partial unseen? path)) (map-indexed factory))
              adjacent'' (into adjacent' xform (get graph node))]
          (recur graph dest adjacent'' f-cost f-heur))))))
(defn a*-seq
  "Construct a lazy sequence of calls to `next-a*-path`, returning the shortest path first."
  [graph dest adjacent distance heuristic]
  (lazy-seq
   (when-let [[path, adjacent'] (next-a*-path graph dest adjacent distance heuristic)]
     (cons path (a*-seq graph dest adjacent' distance heuristic)))))

(defn cost-to-graph [cost]
  (->> cost
       (map (fn [[k v]] [k (set (keys v))]))
       (into {})))

(defn a*
  "A sequence of paths from `src` to `dest`, shortest first, within the supplied `graph`.
  If the graph is weighted, supply a `distance` function. To make use of A*, supply a 
  heuristic function. Otherwise performs like Dijkstra's algorithm."
  [graph src dest & {:keys [distance heuristic]}]
  (let [init-adjacent (sorted-set-by cmp-step {:node src :cost 0 :entered 0})]
    (a*-seq graph dest init-adjacent
            (or distance (constantly 1))
            (or heuristic (constantly 0)))))

(defn a**
  "A sequence of paths from `src` to `dest`, shortest first, within the supplied `graph`.
  If the graph is weighted, supply a `distance` function. To make use of A*, supply a 
  heuristic function. Otherwise performs like Dijkstra's algorithm."
  [graph src dest & {:keys [distance heuristic]}]
  (let [cost graph
        graph (cost-to-graph cost)
        init-adjacent (sorted-set-by cmp-step {:node src :cost 0 :entered 0})]
    (a*-seq graph dest init-adjacent
            (or distance (constantly 1))
            (or heuristic (constantly 0)))))

(defn bron-kerbosch
  "Use to find all cliques of a graph/network"
  ([nodes neighbours] (bron-kerbosch #{} nodes #{} neighbours))
  ([r nodes x neighbours]
   (if (every? empty? [nodes x])
     [r]
     (loop [nodes nodes
            x x
            result []]
       (if (empty? nodes)
         result
         (let [node (first nodes)
               nodes (disj nodes node)
               result (into result
                            (bron-kerbosch (conj r node)
                                           (set/intersection nodes (neighbours node))
                                           (set/intersection x (neighbours node))
                                           neighbours))
               x (conj x node)]
           (recur nodes x result)))))))

(defn gcd
  "Greatest Common Denominator"
  [x y]
  (cond (= x 0) y
        (= y 0) x
        (= x y) x
        (> x y) (if (zero? (rem x y)) y  (recur (- x y) y))
        :else (if (zero? (rem y x)) x (recur y (- y x)))))

(defn lcm
  "Lowest Common Multiplier"
  [x y]
  (* (/ x (gcd x y)) y))

(defn visit-all-nodes-distances
  "All complete path costs starting at start-coord in a weighted graph.

  Tracks visited nodes only along the current path, so it enumerates every
  route that visits all reachable nodes. This is a DFS, not a shortest-path
  search, and can be factorial in the worst case.
  graph must be {node {neighbour weight}}.

  Example:
    (visit-all-nodes-distances {:a {:b 2}
                                :b {:a 2}}
                               :a)
    ;;=> (2)

  AoC 2015 day 9:
    (apply min (mapcat #(visit-all-nodes-distances g %) (keys g)))"
  ([graph start-coord]
   (visit-all-nodes-distances (ensure-weighted-graph graph) start-coord #{} 0))
  ([graph start-coord visited distance]
   (let [visited (conj visited start-coord)
         nexts (->> (graph start-coord)
                    (reject (fn [[next-coord _]] (visited next-coord))))]
     (if (empty? nexts)
       [distance]
       (mapcat (fn [[next-coord dist]]
                 (visit-all-nodes-distances graph
                                            next-coord
                                            visited
                                            (+ distance dist))) nexts)))))

(defn visit-all-cyclic-distances
  "All cycle costs that start and end at start in a weighted graph.

  DFS with a path-local visited set. When no unvisited neighbour remains,
  it closes the cycle using the edge back to start, so the last node must
  have an edge back to start or the closure cost is nil.
  graph must be {node {neighbour weight}}.

  Example:
    (visit-all-cyclic-distances {:a {:b 2}
                                 :b {:a 3}}
                                :a)
    ;;=> (5)

  AoC 2015 day 13 uses this to score circular seating arrangements."
  ([graph start]
   (visit-all-cyclic-distances (ensure-weighted-graph graph) start start #{} 0))
  ([graph curr end visited acc]
   (let [i (->> (graph curr)
                (reject (fn [[k _]] (visited k))))]
     (if (empty? i)
       [(+ acc (get-in graph [curr end]))]
       (mapcat (fn [[k v]]
                 (visit-all-cyclic-distances graph
                                             k
                                             end
                                             (conj visited curr)
                                             (+ v acc))) i)))))

(defn includes-count [^String s ^String sub]
  (loop [count 0
         from-index 0]
    (let [idx (.indexOf s sub from-index)]
      (if (= idx -1)
        count
        (recur (inc count) (+ idx (.length sub)))))))

(defn replace-nth [^String s ^String sub ^String replacement n]
  (let [sub-len (.length sub)]
    (loop [count 0
           idx 0]
      (let [found-idx (.indexOf s sub idx)]
        (cond
          (= found-idx -1) ;; não achou mais ocorrências
          s

          (= (inc count) n) ;; achou a N-ésima ocorrência
          (str (subs s 0 found-idx) replacement (subs s (+ found-idx sub-len)))

          :else ;; continua procurando
          (recur (inc count) (+ found-idx 1)))))))

(defn digits-to-number [number-seq]
  (reduce (fn [acc n] (+ (* acc 10) n)) 0 number-seq))

;; Linear systems.
;;
;; A linear equation is an augmented row [coefficients constant], meaning
;;   (reduce + (map * coefficient variable)) = constant,
;; e.g. [{"W" 1 "A" -1} 2] means W - A = 2.
;;
;; (gauss-jordan-elimination equations) returns {variable-name solved-equation},
;; with every solved equation normalized so its variable has coefficient 1.
(defn- substitute
  [[coefficients constant :as equation]
   [variable-name [solved-coefficients solved-constant]]]
  (if-let [coefficient (coefficients variable-name)]
    [(->> (update-vals solved-coefficients #(* (- coefficient) %))
          (merge-with + coefficients)
          (remove (comp zero? val))
          (into {}))
     (- constant (* coefficient solved-constant))]
    equation))

(defn- substitute-solved-variables [equation solved-equations]
  (reduce substitute equation solved-equations))

(defn- divide-both-sides [[coefficients constant] divisor]
  [(update-vals coefficients #(/ % divisor)) (/ constant divisor)])

(defn- solve-for-variable
  "Isolate the first variable of `equation` by dividing through by its
   coefficient. Returns [variable-name solved-equation]."
  [[coefficients _ :as equation]]
  (let [[variable-name coefficient] (first coefficients)]
    [variable-name (divide-both-sides equation coefficient)]))

(defn- no-variables?
  "True when substitution eliminated every variable, leaving a constant
   equation (0 = constant)."
  [[coefficients _]]
  (empty? coefficients))

(defn- back-substitute
  "Substitute a newly solved variable into every previously solved equation,
   keeping each one reduced against the variables solved so far."
  [solved-equations [variable-name solved-equation]]
  (update-vals solved-equations #(substitute % [variable-name solved-equation])))

(defn gauss-jordan-elimination
  "Solve a linear system by Gauss-Jordan elimination (via substitution).

    [{\"W\" 1 \"A\" -2} 2] which is the equation W - 2A == 2
   `equations` is a collection of [coefficients constant] rows. Returns
   {variable-name solved-equation} for each variable that could be isolated."
  [equations]
  (reduce
   (fn [solved-equations equation]
     (let [reduced-equation (substitute-solved-variables equation solved-equations)]
       (if (no-variables? reduced-equation)
         solved-equations
         (let [[variable-name solved-equation] (solve-for-variable reduced-equation)]
           (-> solved-equations
               (back-substitute [variable-name solved-equation])
               (assoc variable-name solved-equation))))))
   {} equations))
