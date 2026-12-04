(ns aoc15.day17
  (:require [clojure.test :as t]
            [core :as c]))

(defn binary-search
  ([total containers] (binary-search 0 0 total containers))
  ([lts cnt total [head & tail :as containers]]
   (cond (= lts total) [cnt]
         (> lts total) []
         (empty? containers) []
         :else (concat (binary-search (+ lts head) (inc cnt) total tail)
                       (binary-search lts cnt total tail)))))

(defn part1 [file]
  (->> (c/get-input file)
       (c/extract-numbers)
       (binary-search 150)
       (count)))

(t/set-test part1
            (t/is (= 1304 (part1 "input.txt"))))

(defn part2 [file]
  (->> (c/get-input file)
       (c/extract-numbers)
       (binary-search 150)
       (sort)
       (partition-by identity)
       (first)
       (count)))

(t/set-test part2
            (t/is (= 18 (part2 "input.txt"))))
