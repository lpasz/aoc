(ns aoc15.day09
  (:require [clojure.test :as t]
            [core :as c]))

(defn parse-input [file]
  (->> (c/get-input file)
       (re-seq #"(\w+) to (\w+) = (\d+)")
       (map rest)
       (map (c/fnvec identity identity parse-long))
       (reduce
        (fn [acc [from to distance]]
          (-> acc
              (update to (fn [dists] (update (or dists {}) from #(min (or % c/inf) distance))))
              (update from (fn [dists] (update (or dists {}) to #(min (or % c/inf) distance)))))) {})))

(defn part [file min-max]
  (let [graph (parse-input file)]
    (->> graph
         (keys)
         (mapcat #(c/visit-all-nodes-distances graph %))
         (apply min-max))))

(defn part1 [file]
  (part file min))

(t/set-test part1
            (t/is (= 605 (part1 "example.txt")))
            (t/is (= 141 (part1 "input.txt"))))

(defn part2 [file]
  (part file max))

(t/set-test part2
            (t/is (= 982 (part2 "example.txt")))
            (t/is (= 736 (part2 "input.txt"))))


