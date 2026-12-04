(ns aoc24.day10
  (:require [clojure.test :as t]
            [core :as c]))

(defn all-peaks-starting-from [[coord n] path mtx]
  (if (= 9 n (count path))
    {:peak-coord coord :peak-path (conj path coord)}
    (->> coord
         (c/up-down-left-right)
         (keep (fn [ncoord] (when-let [value (get mtx ncoord)] [ncoord value])))
         (filter (fn [[ncoord nn]] (and (not (path ncoord))
                                        (= (inc n) nn))))
         (map #(all-peaks-starting-from % (conj path coord) mtx)))))

(defn- unique-peaks-by [file kind]
  (let [mtx (c/to-matrix (c/get-input file) #(re-seq #"." %) parse-long)
        trailheads (filter (fn [[_coord n]] (and (number? n) (zero? n))) mtx)]
    (->> trailheads
         (map #(all-peaks-starting-from % #{} mtx))
         (map flatten)
         (map #(map kind %))
         (map set)
         (map count)
         (c/sum))))

(defn part1 [file]
  (-> file (unique-peaks-by :peak-coord)))

(t/set-test part1
            (t/is (= 538 (part1 "input.txt")))
            (t/is (= 36 (part1 "example.txt"))))

(defn part2 [file]
  (-> file (unique-peaks-by :peak-path)))

(t/set-test part2
            (t/is (= 1110 (part2 "input.txt")))
            (t/is (= 81 (part2 "example.txt"))))
