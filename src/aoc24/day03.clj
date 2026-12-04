(ns aoc24.day03
  (:require [clojure.test :as t]
            [core :as c]))

(defn mul [expr]
  (->> expr
       (re-seq #"\d{1,3}")
       (map parse-long)
       (reduce *)))

(defn part1 [file]
  (->> (re-seq #"mul\(\d{1,3},\d{1,3}\)" (c/get-input file))
       (map mul)
       (reduce +)))

(t/set-test part1
            (t/is (= 179571322 (part1 "input.txt")))
            (t/is (= 161 (part1 "example.txt"))))

(defn part2 [file]
  (->> (re-seq #"(mul\(\d{1,3},\d{1,3}\)|do\(\)|don't\(\))" (c/get-input file))
       (map first)
       (reduce
        (fn [[acc enabled?] itm]
          (cond (= itm "do()") [acc true]
                (= itm "don't()") [acc false]
                enabled? [(+ acc (mul itm)) enabled?]
                :else [acc enabled?]))
        [0 true])
       (first)))

(t/set-test part2
            (t/is (= 103811193 (part2 "input.txt")))
            (t/is (= 48 (part2 "example2.txt"))))
