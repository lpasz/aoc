(ns aoc24.day18
  (:require [clojure.test :as t]
            [core :as c]))

(defn after-n-bytes-shortest-path [file n-bytes [x y :as size]]
  (let [nums (c/extract-numbers (c/get-input file))
        pairs (take n-bytes (partition 2 nums))
        mtx (c/create-matrix (inc x) (inc y) \.)
        mtx (c/add-to-matrix mtx pairs \#)
        graph (c/cost-to-graph (c/matrix-to-graph mtx))
        dist (c/unweighted-graph-distances graph [0 0])]
    [(last pairs) (dist size)]))

(defn part1 [file after-n-bytes size]
  (second (after-n-bytes-shortest-path file after-n-bytes size)))

(t/set-test part1
            (t/is (= 262 (part1 "input.txt" 1024 [70 70])))
            (t/is (= 22 (part1 "example.txt" 12 [6 6]))))

(defn part2 [file start-byte size]
  (let [nums (c/extract-numbers (c/get-input file))]
    (loop [rng (range start-byte (count nums))]
      (let [[fh sh] (split-at (quot (count rng) 2) rng)
            shh (first sh)
            sht (rest sh)
            [_coord1 dist1] (after-n-bytes-shortest-path file shh size)
            [coord2 dist2]  (after-n-bytes-shortest-path file (inc shh) size)
            where [(nil? dist1) (nil? dist2)]]
        (case where
          [true true] (recur fh)
          [false false] (recur sht)
          [false true] coord2)))))

(t/set-test part2
            (t/is (= (part2 "input.txt" 1024 [70 70]) (quote (22 20))))
            (t/is (= (part2 "example.txt" 12 [6 6]) (quote (6 1)))))

