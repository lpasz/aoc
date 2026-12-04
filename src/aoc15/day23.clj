(ns aoc15.day23
  (:require [clojure.test :as t]
            [core :as c]))
  (defn part1 [file] :part1)

(t/set-test part1
            (t/is (= :boom (part1 "input.txt"))))
  (defn part2 [file] :part2)

(t/set-test part2
            (t/is (= :boom (part2 "input.txt"))))
