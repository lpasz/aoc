(ns aoc22.day06
  (:require [clojure.test :as t]
            [core :as c]))

(defn idx-first-distinct-seq [n coll]
  (loop [seq coll i 0]
    (if (apply distinct? (take n seq))
      (+ i n)
      (recur (rest seq) (inc i)))))

(defn part1 [text] (idx-first-distinct-seq 4 text))

(t/set-test part1
            (t/is (= 1538 (part1 (c/get-input "input.txt")))))
(defn part2 [text] (idx-first-distinct-seq 14 text))

(t/set-test part2
            (t/is (= 2315 (part2 (c/get-input "input.txt")))))

