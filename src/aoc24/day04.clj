(ns aoc24.day04
  (:require [clojure.test :as t]
            [core :as c]))

(defn spell-xmas? [coords mtx]
  (= "XMAS" (->> coords (map mtx) (reduce str))))

(defn part1 [file]
  (let [mtx (c/to-matrix (c/get-input file))]
    (->> (keys mtx)
         (mapcat #(c/cross-and-x % 3))
         (filter #(spell-xmas? % mtx))
         (count))))

(t/set-test part1
            (t/is (= 2427 (part1 "input.txt")))
            (t/is (= 18 (part1 "example.txt"))))

(defn part2 [file]
  (let [mtx (c/to-matrix (c/get-input file))]
    (->> mtx
         (c/filter-by-value #(= \A %))
         (map #(->> (first %) (c/diagonals) (map mtx)))
         (filter (set (c/rotations [\M \M \S \S])))
         (count))))

(t/set-test part2
            (t/is (= 1900 (part2 "input.txt")))
            (t/is (= 9 (part2 "example.txt"))))
