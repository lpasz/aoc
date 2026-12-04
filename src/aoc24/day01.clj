(ns aoc24.day01
  (:require [clojure.test :as t]
            [core :as c]))

(defn parse-input [file]
  (->> (re-seq #"\d+" (c/get-input file))
       (map parse-long)
       (partition 2)
       (apply map vector)))

(defn part1 [file]
  (->> (parse-input file)
       (map sort)
       ((fn [[a b]] (interleave a b)))
       (partition 2)
       (map (fn [[a b]] (- a b)))
       (map abs)
       (reduce +)))

(t/set-test part1
            (t/is (= 2367773 (part1 "input.txt")))
            (t/is (= 11 (part1 "example.txt"))))

(defn part2 [file]
  (let [[a b] (parse-input file)
        b (frequencies b)]
    (->> a
         (map #(* % (get b % 0)))
         (reduce +))))

(t/set-test part2
            (t/is (= 21271939 (part2 "input.txt")))
            (t/is (= 31 (part2 "example.txt"))))

