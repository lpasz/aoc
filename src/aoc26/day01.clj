(ns aoc26.day01
  (:require [core :as c]
            [clojure.test :as t]))

(defn part1 [file-path]
  (->> file-path
       (c/get-input)
       (c/extract-numbers)
       (frequencies)
       (sort-by second)
       (map first)
       (take-last 3)
       (c/product)))

(t/set-test part1
  (t/is (= 186276 (part1 "example.txt")))
  (t/is (= 112105312 (part1 "input.txt"))))

(defn part2 [file-path]
  (->> file-path
       (c/get-input)
       (c/extract-numbers)
       (frequencies)
       (sort-by second)
       (map first)
       (take 3)
       (c/product)))

(t/set-test part2
  (t/is (= 193050 (part2 "example.txt")))
  (t/is (= 142554384 (part2 "input.txt"))))
