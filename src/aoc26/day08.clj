(ns aoc26.day08
  (:require [core :as c]
            [clojure.string :as str]
            [clojure.test :as t]))

(defn parse [p]
  (->> (c/get-input p)
       (str/split-lines)
       (map #(condp re-matches %
               #"Seed: (\w+)" :>> (fn [[_ seed]] (vec seed))
               #"Password start: (\d+)" :>> (fn [[_ start]] (parse-long start))
               #"Password length: (\d+)" :>> (fn [[_ end]] (parse-long end))))))

(defn seeder [seed start len]
  (let [max-len (+ start len)]
    (loop [password seed
           n 0]
      (if (>= (count password) max-len)
        (->> (range start max-len)
             (map dec)
             (map password)
             (apply str))
        (recur (->> (range n max-len)
                    (take n)
                    (reverse)
                    (map dec)
                    (map password)
                    (reduce conj password))
               (inc n))))))

(defn part1 [file-path] (apply seeder (parse file-path)))

(t/set-test part1
            (t/is (= "dceacbed" (part1 "example.txt")))
            (t/is (= "sdpbwhcbpghcssbw" (part1 "input.txt"))))

(defn unstep-pos
  "seed is a vector, index start at 0 and target-pos is actual position, so it starts at 1"
  [seed target-pos]
  (loop [step 0
         size (count seed)]
    (cond (<= target-pos (count seed)) (seed (dec target-pos))
          (<= target-pos size) (unstep-pos seed (+ step (- size target-pos)))
          :else (recur (inc step) (+ size (inc step))))))

(defn part2 [file-path]
  (let [[seed s len] (parse file-path)
        start (+ 100000000000000 s)]
    (->> (range start (+ start len))
         (map #(unstep-pos seed %))
         (apply str))))

(t/set-test part2
            (t/is (= "edebcaac" (part2 "example.txt")))
            (t/is (= "dppcsdpghwbsdpgc" (part2 "input.txt"))))

