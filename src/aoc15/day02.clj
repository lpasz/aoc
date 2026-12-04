(ns aoc15.day02
  (:require [clojure.test :as t]
            [core :as c]))

(defn calc-wrap [[x y z]]
  (let [areas [(* x y)
               (* y z)
               (* x z)]
        area (->> areas
                  (map #(* % 2))
                  (c/sum))]
    (+ area (apply min areas))))

(defn calc-ribbon [dim]
  (let [[m1 m2] (sort dim)]
    (+ (* 2 m1) (* 2 m2) (c/product dim))))

(defn parse-input [file]
  (->> (c/get-input file)
       (re-seq #"\d+")
       (map parse-long)
       (partition 3)))

(defn part1 [file]
  (->> (parse-input file)
       (map calc-wrap)
       (c/sum)))

(t/set-test part1
            (t/is (= 1588178 (part1 "input.txt"))))

(defn part2 [file]
  (->> (parse-input file)
       (map calc-ribbon)
       (c/sum)))

(t/set-test part2
            (t/is (= 3783758 (part2 "input.txt"))))

