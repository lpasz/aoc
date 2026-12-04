(ns aoc26.day04
  (:require [core :as c]
            [clojure.test :as t]
            [clojure.string :as s]))

(defn known [s]
  (keep-indexed (fn [i itm] (when (not= \? itm) [i itm])) s))

(defn fit? [k n]
  (loop [items (seq k) acc {}]
    (if (not-empty items)
      (let [[[pos color] & rest] items
            idx (mod pos n)]
        (if (#{color :not-found} (get acc idx :not-found))
          (recur rest (assoc acc idx color))
          false))
      true)))

(defn smallest-intruction [line]
  (let [k (known line)]
    (->> (c/inc-range 1 (count line))
         (filter #(fit? k %))
         (first))))

(defn part1 [file-path]
  (->> (c/get-input file-path)
       (s/split-lines)
       (map smallest-intruction)
       (c/sum)))

(t/set-test part1
            (t/is (= 16 (part1 "example.txt")))
            (t/is (= 7862 (part1 "input.txt"))))

(defn part2 [file-path]
  (->> (c/get-input file-path)
       (s/split-lines)
       (apply str)
       (smallest-intruction)))

(t/set-test part2
            (t/is (= 16 (part2 "example2.txt")))
            (t/is (= 1749 (part2 "input.txt"))))
