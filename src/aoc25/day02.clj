(ns aoc25.day02
  (:require [clojure.test :as t]
            [core :as c]))

(defn parse-input [file]
  (->> (c/get-input file)
       (c/extract-natural-numbers)
       (partition 2)))

(defn repetition-in-range [[start-at ends-at] patterns]
  (->> (c/inc-range start-at ends-at)
       (keep (fn [number]
               (let [snum (str number)
                     founds (->> patterns (map #(re-find % snum)) (map first) (set))]
                 (when (founds snum)
                   number))))))

(defn part1 [file]
  (->> (parse-input file)
       (mapcat #(repetition-in-range % [#"(.+)\1"]))
       (c/sum)))

(t/set-test part1
            (t/is (= 1227775554 (part1 "example.txt")))
            (t/is (= 20223751480 (part1 "input.txt"))))

(defn part2 [file]
  (->> (parse-input file)
       (mapcat #(repetition-in-range % [#"(.+?)\1+" #"(.+)\1+"]))
       (c/sum)))

(t/set-test part2
            (t/is (= 4174379265 (part2 "example.txt")))
            (t/is (= 30260171216 (part2 "input.txt"))))

