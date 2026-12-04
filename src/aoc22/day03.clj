(ns aoc22.day03
  (:require [clojure.test :as t]
            [core :as c]
            [clojure.string :as s]
            [clojure.set :as set]))

(def priorities (into {} (mapcat (fn [i] [[(char (+ i (int \a))) (+ i 1)]
                                          [(char (+ i (int \A))) (+ i 27)]])
                                 (range 0 26))))

(defn split-in-half [text]
  (let [size (count text)
        middle (quot size 2)]
    (split-at middle (seq text))))

(defn priority-of-intersection [items]
  (->> items
       (map set)
       (apply set/intersection)
       (first)
       (priorities)))

(defn part1 [text]
  (->> (s/split-lines text)
       (reduce #(+ %1 (-> %2 split-in-half priority-of-intersection)) 0)))

(t/set-test part1
            (t/is (= 157 (part1 (c/get-input "example.txt"))))
            (t/is (= 7980 (part1 (c/get-input "input.txt")))))

(defn part2 [text]
  (->> (s/split-lines text)
       (partition 3)
       (reduce #(+ %1 (priority-of-intersection %2)) 0)))

(t/set-test part2
            (t/is (= 70 (part2 (c/get-input "example.txt"))))
            (t/is (= 2881 (part2 (c/get-input "input.txt")))))


