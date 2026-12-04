(ns aoc15.day10
  (:require [clojure.test :as t]
            [core :as c]))

(defn look-say [s]
  (->> (partition-by identity s)
       (mapcat #(vector (count %) (first %)))
       (apply str)))

(defn look-say-rounds [n s]
  (loop [n n
         state s]
    (if (zero? n)
      state
      (recur (dec n) (look-say state)))))

(defn part1 [file]
  (count (look-say-rounds 40 (c/get-input file))))

(t/set-test part1
            (t/is (= 492982 (part1 "input.txt"))))

(defn part2 [file]
  (count (look-say-rounds 50 (c/get-input file))))

(t/set-test part2
            (t/is (= 6989950 (part2 "input.txt"))))

