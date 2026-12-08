(ns aoc26.day08
  (:require [core :as c]
            [clojure.string :as str]
            [clojure.test :as t]))

(defn parse [p]
  (->> (c/get-input p)
       (str/split-lines)
       (map #(condp re-matches %
               #"Seed: (\w+)" :>> (fn [[_ seed]] seed)
               #"Password start: (\d+)" :>> (fn [[_ start]] (parse-long start))
               #"Password length: (\d+)" :>> (fn [[_ end]] (parse-long end))))))

(defn seeder [seed start len]
  (let [max-len (+ start len)]
    (loop [password (vec seed)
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

(defn part2 [file-path]
  (let [[seed s len] (parse file-path)]
    (seeder seed (+ 100000000000000 s) len)))

(t/set-test part2
            (t/is (= :boom (part2 "example.txt")))
            (t/is (= :boom (part2 "input.txt"))))



