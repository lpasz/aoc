(ns aoc26.day04
  (:require [core :as c]
            [clojure.test :as t]
            [clojure.string :as s]))

(defn known [s]
  (keep-indexed (fn [i itm] (when (not= \? itm) [i itm])) s))

(defn group [k n]
  (->> k
       (group-by (fn [[i _]] (mod i n)))
       (map (fn [[k v]] [k (->> v (map second) (set))]))
       (into {})))

(defn fit? [k]
  (every? #(= 1 (count (val %))) k))

(defn smallest-intruction [line]
  (let [k (known line)]
    (->> (c/inc-range 1 (count line)) 
         (filter #(fit? (group k %)))
         (first))))

(defn part1 [file-path]
  (->> (c/get-input file-path)
       (s/split-lines)
       (map smallest-intruction)
       (c/sum)))

(t/set-test part1
            (t/is (= 16 (part1 "example.txt")))
  (t/is (= :boom (part1 "input.txt")))
            )

; (defn part2 [file-path] :part2)

; (t/set-test part2
;   (t/is (= :boom (part2 "example.txt")))
;   (t/is (= :boom (part2 "input.txt"))))
