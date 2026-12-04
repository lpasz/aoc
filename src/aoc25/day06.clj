(ns aoc25.day06
  (:require [clojure.test :as t]
            [core :as c]
            [clojure.string :as str]))

(defn parse [file-path]
  (str/split-lines (c/get-raw file-path)))

(defn part1 [file-path]
  (->> (parse file-path)
       (map str/trim)
       (map #(str/split % #"\s+"))
       (c/transpose)
       (map (fn [coll]
              (reduce (fn [acc itm]
                        (case itm
                          "*" (c/product acc)
                          "+" (c/sum acc)
                          (conj acc (parse-long itm))))
                      []
                      coll)))
       (c/sum)))

(t/set-test part1
            (t/is (= 4277556 (part1 "example.txt")))
            (t/is (= 6417439773370 (part1 "input.txt"))))

(defn charlist-to-int [coll]
  (->> coll
       (filter #(Character/isDigit %))
       (str/join)
       (parse-long)))

(defn part2 [file-path]
  (->> (parse file-path)
       (map seq)
       (c/transpose)
       (mapcat (fn [coll]
                 (let [n (charlist-to-int coll)]
                   (case (peek coll)
                     \* ["*" n]
                     \+ ["+" n]
                     (when n [n])))))

       (partition-by string?)
       (partition 2)
       (map (fn [[[op] rest]]
              (case op
                "+" (c/sum rest)
                "*" (c/product rest))))
       (c/sum)))

(t/set-test part2
            (t/is (= 3263827 (part2 "example.txt")))
            (t/is (= 11044319475191 (part2 "input.txt"))))
