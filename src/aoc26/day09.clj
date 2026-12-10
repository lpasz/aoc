(ns aoc26.day09
  (:require [core :as c]
            [clojure.string :as str]
            [clojure.test :as t]))

(defn calc-print-time [print [x y]]
  (case print
    \| (* 2 (+ (inc y) (* 1000 x)))
    \- (* 3 (+ (inc y) (* 1000 x)))
    \F (* 5 (+ (inc y) (* 1000 x)))
    \7 (* 7 (+ (inc y) (* 1000 x)))
    \L (* 11 (+ (inc y) (* 1000 x)))
    \J (* 13 (+ (inc y) (* 1000 x)))
    0))

(defn open-down?    [tile] (contains? #{\| \L \J} tile))
(defn open-up?  [tile] (contains? #{\| \F \7} tile))
(defn open-right?  [tile] (contains? #{\- \7 \J} tile))
(defn open-left? [tile] (contains? #{\- \F \L} tile))
(defn closed-up?    [tile] (contains? #{\# \- \L \J} tile))
(defn closed-down?  [tile] (contains? #{\# \- \7 \F} tile))
(defn closed-left?  [tile] (contains? #{\# \| \7 \J} tile))
(defn closed-right? [tile] (contains? #{\# \| \L \F} tile))

(defn single-possibility [mtx coord value]
  (when (= value \.)
    (->> (c/up-down-left-right coord)
         (map #(get mtx % \#))
         (c/then
          [[up down left right]]
          (let [open-down?    (open-down? down)
                open-up?  (open-up? up)
                open-right?  (open-right? right)
                open-left? (open-left? left)
                closed-up?    (closed-up? up)
                closed-down?  (closed-down? down)
                closed-left?  (closed-left? left)
                closed-right? (closed-right? right)]
            (cond
              (and closed-up? closed-left?) \F
              (and closed-up? closed-right?) \7
              (and closed-down? closed-left?) \L
              (and closed-down? closed-right?) \J

              (and closed-up? closed-down?) \-
              (and closed-left? closed-right?) \|

              (and open-up? open-down?) \|
              (and open-left? open-right?) \-

              (and open-up? open-left?) \J
              (and open-up? open-right?) \L
              (and open-down? open-left?) \7
              (and open-down? open-right?) \F
              :else nil))))))

(defn replace-possible [mtx]
  (let [new-mtx (reduce (fn [mtx [coord itm]]
                          (if-let [shape (single-possibility mtx coord itm)]
                            (assoc mtx coord shape)
                            mtx))
                        mtx
                        mtx)]
    (if (= new-mtx mtx)
      new-mtx
      (recur new-mtx))))

(defn print-time [mtx]
  (->> mtx
       (map (fn [[coord printed]] (calc-print-time printed coord)))
       (c/sum)))

(defn part1 [file-path]
  (-> (c/get-input file-path)
      (c/to-matrix)
      (replace-possible)
      (print-time)))

(t/set-test part1
            (t/is (= 50104 (part1 "example.txt")))
            (t/is (= 1853455 (part1 "example2.txt")))
            (t/is (= 290521 (part1 "example3.txt")))
            (t/is (= 7976009703 (part1 "input.txt"))))

(def shapes {\| #{:up :down}
             \- #{:<- :->}
             \F #{:down :->}
             \7 #{:down :<-}
             \L #{:up :->}
             \J #{:up :<-}})

(defn leave-dir [value enter]
  (let [sides (shapes value #{})]
    (when (sides enter)
      (first (disj sides enter)))))

(defn ring-size [mtx start]
  (loop [coord start
         side (first (shapes (mtx start)))
         n 1]
    (let [nxt ((c/directions coord) side)
          out (leave-dir (mtx nxt) (c/oposite-dir side))]
      (cond (nil? out) nil
            (= nxt start) n
            :else (recur nxt out (inc n))))))

(defn candidates [mtx coord]
  (when (= \. (mtx coord))
    (->> shapes
         (filter
          (fn [[_shape candidate-sides]]
            (->> coord
                 (c/directions)
                 (every?
                  (fn [[next-side next-coord]]
                    (let [next-shape (get mtx next-coord \#)
                          candidate-connect-next? (contains? candidate-sides next-side)
                          next-connect-back? (contains? (shapes next-shape #{}) (c/oposite-dir next-side))
                          repairable-dmg? (= \. next-shape)
                          both-connect? (= true candidate-connect-next? next-connect-back?)
                          none-connect? (= false candidate-connect-next? next-connect-back?)]
                      (or repairable-dmg?
                          both-connect?
                          none-connect?)))))))
         (map key))))

(defn place [mtx coord shape]
  (reduce (fn [mtx pos]
            (if-let [shape (single-possibility mtx pos (mtx pos))]
              (assoc mtx pos shape)
              mtx))
          (assoc mtx coord shape)
          (vals (c/directions coord))))

(defn small-ring? [mtx total coord]
  (let [n (ring-size mtx coord)]
    (and n (< n total))))

(defn replace-open [mtx]
  (let [total (count (c/reject #(= \# (val %)) mtx))]
    (reduce (fn [acc coord]
              (let [[a b :as options] (candidates acc coord)]
                (if (not= 2 (count options))
                  acc
                  (let [with-a (place acc coord a)
                        with-b (place acc coord b)]
                    (cond (small-ring? with-a total coord) with-b
                          (small-ring? with-b total coord) with-a
                          :else acc)))))
            mtx
            (keys mtx))))

(defn part2 [file-path]
  (loop [mtx (-> (c/get-input file-path)
                 (c/to-matrix)
                 (replace-possible))]
    (let [nxt (-> mtx
                  (replace-open)
                  (replace-possible))]
      (if (= nxt mtx)
        (print-time mtx)
        (recur nxt)))))

(t/set-test part2
            (t/is (= 50104 (part2 "example.txt")))
            (t/is (= 662985 (part2 "example3.txt")))
            (t/is (= 2663193 (part2 "example2.txt")))
            (t/is (= 8752893467 (part2 "input.txt"))))
