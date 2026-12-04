(ns aoc24.day07
  (:require [clojure.test :as t]
            [clojure.string :as s]
            [core :as c]))

(defn recursive-find [target remaining acc operations]
  (if-let [curr (first remaining)]
    (->> operations
         (map #(recursive-find target
                               (rest remaining)
                               (% acc curr)
                               operations))
         (reduce #(or %1 %2)))
    (= target acc)))

(defn- part [file operations]
  (->> (s/split (c/get-input file) #"\n")
       (map #(re-seq #"\d+" %))
       (map #(map parse-long %))
       (filter #(recursive-find (first %) (rest %) 0 operations))
       (map first)
       (c/sum)))

(defn part1 [file] (part file [+ *]))

(t/set-test part1
            (t/is (= 945512582195 (part1 "input.txt")))
            (t/is (= 3749 (part1 "example.txt"))))

(defn || [a b]
  (parse-long (str a b)))

(defn part2 [file]
  (part file [+ * ||]))

(t/set-test part2
            (t/is (= 271691107779347 (part2 "input.txt")))
            (t/is (= 11387 (part2 "example.txt"))))



