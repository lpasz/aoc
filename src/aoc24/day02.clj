(ns aoc24.day02
  (:require [clojure.test :as t]
            [core :as c]
            [clojure.string :as s]))

(defn safe? [[n1 n2 :as nums]]
  (let [op (if (> n1 n2) > <)]
    (->> nums
         (partition 2 1)
         (map (fn [[n1 n2]] (and (op n1 n2) (<= 1 (abs (- n1 n2)) 3))))
         (every? true?))))

(defn parse-input [file]
  (->>  (s/split (c/get-input file) #"\n")
        (map #(re-seq #"\d+" %))
        (map #(map parse-long %))))

(defn part1 [file]
  (->> (parse-input file)
       (filter safe?)
       (count)))

(t/set-test part1
            (t/is (= 670 (part1 "input.txt")))
            (t/is (= 2 (part1 "example.txt"))))

(defn remove-at [n coll]
  (concat (subvec coll 0 (dec n)) (subvec coll n (count coll))))

(defn safe-even-without-one? [numbers]
  (or (safe? numbers)
      (->> (range 0 (count numbers))
           (map #(remove-at (inc %) (vec numbers)))
           (some safe?))))
(defn part2 [file]
  (->> (parse-input file)
       (filter safe-even-without-one?)
       (count)))

(t/set-test part2
            (t/is (= 700 (part2 "input.txt")))
            (t/is (= 4 (part2 "example.txt"))))



