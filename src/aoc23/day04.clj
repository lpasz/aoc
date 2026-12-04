(ns aoc23.day04
  "Scratchcards"
  (:require [clojure.test :as t]
            [clojure.string :as str]
            [clojure.set :as set]
            [core :as c]))

(defn- parse-digits [txt]
  (->> (re-seq #"\d+" txt)
       (map c/parse-int)))

(defn- calc-points [my-wins]
  (if-not (= (count my-wins) 0)
    (->> (repeat (count my-wins) 1)
         (reduce #(* 2 %1 %2) 1/2))
    0))

(defn- parse-input [inp]
  (->> (str/split-lines inp)
       (map #(re-seq #"(.*):(.*)\|(.*)" %))
       (map (fn [[[_line card-num win-nums my-nums]]]
              (let [card-id (first (parse-digits card-num))
                    win-nums (set (parse-digits win-nums))
                    my-nums (set (parse-digits my-nums))
                    my-wins (set/intersection win-nums my-nums)]
                [card-id {:scratchcard/number-of-copies 1
                          :scratchcard/points (calc-points my-wins)
                          :scratchcard/winning-numbers-count (count my-wins)}])))
       (into (sorted-map))))

(defn- inc-number-of-copies-of-scratchcards [all-scratchcards scratchcards-to-inc amount]
  (reduce (fn [all-scratchcards scratchcard-to-inc]
            (update-in all-scratchcards
                       [scratchcard-to-inc :scratchcard/number-of-copies]
                       #(+ amount %)))
          all-scratchcards
          scratchcards-to-inc))

(defn- recalc-number-of-copies [all-scratchcards]
  (reduce (fn [all-scratchcards scratchcard-id]
            (let [win-count (get-in all-scratchcards [scratchcard-id :scratchcard/winning-numbers-count])
                  number-of-copies (get-in all-scratchcards [scratchcard-id :scratchcard/number-of-copies])
                  scratchcard-to-inc (range (inc scratchcard-id) (inc (+ scratchcard-id win-count)))]
              (inc-number-of-copies-of-scratchcards all-scratchcards
                                                    scratchcard-to-inc
                                                    number-of-copies)))
          all-scratchcards
          (keys all-scratchcards)))

(defn part1 [inp]
  (->> (parse-input inp)
       (vals)
       (map :scratchcard/points)
       (apply +)))

(t/set-test part1
            (t/is (= 13 (part1 (c/get-input "example.txt"))))
            (t/is (= 17803 (part1 (c/get-input "input.txt")))))

(defn part2 [inp]
  (->> (parse-input inp)
       (recalc-number-of-copies)
       (vals)
       (map :scratchcard/number-of-copies)
       (apply +)))

(t/set-test part2
            (t/is (= 30 (part2 (c/get-input "example.txt"))))
            (t/is (= 5554894 (part2 (c/get-input "input.txt")))))

