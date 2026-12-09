(ns aoc26.day09
  (:require [core :as c]
            [clojure.string :as str]
            [clojure.test :as t]))

; # is an obstruction; no traces can pass through this tile.
; . is a damaged trace. A trace clearly was supposed to be here, but you can't tell what shape it needs to be.
; | is a vertical trace. It connects to the tiles above and below it.
; - is a horizontal trace. It connects to its left and right.
; The last four types of tiles are all corner-shaped traces:

;     F connects to the tile below it and the tile to the right.
;     7 connects to the tile below it and the tile to the left.
;     L connects to the tile above it and the tile to the right.
;     J connects to the tile above it and the tile to the left.

(defn calc-print-time [print [x y]]
  (case print
    \| (* 2 (+ (inc y) (* 1000 x)))
    \- (* 3 (+ (inc y) (* 1000 x)))
    \F (* 5 (+ (inc y) (* 1000 x)))
    \7 (* 7 (+ (inc y) (* 1000 x)))
    \L (* 11 (+ (inc y) (* 1000 x)))
    \J (* 13 (+ (inc y) (* 1000 x)))
    0))

; However, these are only the base print times; to find the actual print time of a tile, you need to multiply the base print time by the tile's position factor. The position factor starts at 1; it goes up by 1 for each tile between this tile and the top edge of the board, and it goes up by 1000 for each tile between this tile and the left edge of the board.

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
              (and closed-up? closed-left?) [\F (calc-print-time \F coord)]
              (and closed-up? closed-right?) [\7 (calc-print-time \7 coord)]
              (and closed-down? closed-left?) [\L (calc-print-time \L coord)]
              (and closed-down? closed-right?) [\J (calc-print-time \J coord)]

              (and closed-up? closed-down?) [\- (calc-print-time \- coord)]
              (and closed-left? closed-right?) [\| (calc-print-time \| coord)]

              (and open-up? open-down?) [\| (calc-print-time \| coord)]
              (and open-left? open-right?) [\- (calc-print-time \- coord)]

              (and open-up? open-left?) [\J (calc-print-time \J coord)]
              (and open-up? open-right?) [\L (calc-print-time \L coord)]
              (and open-down? open-left?) [\7 (calc-print-time \7 coord)]
              (and open-down? open-right?) [\F (calc-print-time \F coord)]
              :else nil))))))

(defn replace-possible [mtx printed]
  (let [[new-mtx printed] (reduce
                           (fn [[mtx cnt] [coord itm]]
                             (if-let [[print time] (single-possibility mtx coord itm)]
                               [(assoc mtx coord print) (+ cnt time)]
                               [mtx cnt]))
                           [mtx printed]
                           mtx)]
    (if (= new-mtx mtx)
      [new-mtx printed]
      (recur new-mtx printed))))

(defn part1 [file-path]
  (let [[mtx _time] (-> (c/get-input file-path)
                        (c/to-matrix)
                        (replace-possible 0))]
    (->> mtx
         (map (fn [[coord printed]] (calc-print-time printed coord)))
         (c/sum))))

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

(def inv {:up :down
          :down :up
          :<- :->
          :-> :<-})

(defn leave-dir [value enter]
  (let [sides (shapes value #{})]
    (when (sides enter)
      (first (disj sides enter)))))

(defn ring-size [mtx start]
  (loop [coord start
         side (first (shapes (mtx start)))
         n 1]
    (let [nxt ((c/directions coord) side)
          out (leave-dir (mtx nxt) (inv side))]
      (cond (nil? out) nil
            (= nxt start) n
            :else (recur nxt out (inc n))))))

(defn candidates [mtx coord]
  (->> shapes
       (filter (fn [[_shape sides]]
                 (every? (fn [[side pos]]
                           (let [v (get mtx pos \#)]
                             (or (= v \.)
                                 (= (contains? sides side)
                                    (contains? (shapes v #{}) (inv side))))))
                         (c/directions coord))))
       (map key)))

(defn settle [mtx coord shape]
  (-> mtx
      (assoc coord shape)
      (replace-possible 0)
      (first)))

(defn place [mtx coord shape]
  (reduce (fn [mtx pos]
            (if-let [[shape _time] (single-possibility mtx pos (mtx pos))]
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
              (let [[a b :as options] (when (= \. (acc coord)) (candidates acc coord))]
                (cond (not= 2 (count options)) acc
                      (small-ring? (place acc coord a) total coord) (settle acc coord b)
                      (small-ring? (place acc coord b) total coord) (settle acc coord a)
                      :else acc)))
            mtx
            (keys mtx))))

(defn part2 [file-path]
  (loop [mtx (-> (c/get-input file-path)
                 (c/to-matrix)
                 (replace-possible 0)
                 (first))]
    (let [nxt (replace-open mtx)]
      (if (= nxt mtx)
        (->> mtx
             (map (fn [[coord printed]] (calc-print-time printed coord)))
             (c/sum))
        (recur nxt)))))

(t/set-test part2
            (t/is (= 50104 (part2 "example.txt")))
            (t/is (= 662985 (part2 "example3.txt")))
            (t/is (= 2663193 (part2 "example2.txt")))
            (t/is (= 8752893467 (part2 "input.txt"))))
