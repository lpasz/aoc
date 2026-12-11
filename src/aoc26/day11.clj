(ns aoc26.day11
  (:require [core :as c]
            [clojure.string :as str]
            [clojure.test :as t]))

(defn parse [file]
  (->> (c/get-input file)
       (re-seq #"w+")))

(defn part1 [file-path] (parse [file-path]))

(t/set-test part1
            (t/is (= :boom (part1 "example.txt")))
            (t/is (= :boom (part1 "input.txt"))))

(defn part2 [file-path] :part2)

(t/set-test part2
            (t/is (= :boom (part2 "example.txt")))
            (t/is (= :boom (part2 "input.txt"))))
