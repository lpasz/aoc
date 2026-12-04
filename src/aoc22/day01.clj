(ns aoc22.day01 (:require [clojure.test :as t]
            [core :as c]
            [clojure.string :as s]))

(defn- elf-total-calories [text]
  (->> (s/split text #"\n\n")
       (map (fn [elf] (->> (s/split-lines elf)
                           (map parse-long)
                           (apply +))))
       (sort >)))

(defn part1 [text] (->> (elf-total-calories text) (first)))

(t/set-test part1
            (t/is (= 69528 (part1 (c/get-input "input.txt")))))

(defn part2 [text] (->> (elf-total-calories text) (take 3) (apply +)))

(t/set-test part2
            (t/is (= 206152 (part2 (c/get-input "input.txt")))))

