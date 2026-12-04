(ns aoc26.day03
  (:require [core :as c]
            [clojure.test :as t]))

(defn delta [[px py] [qx qy]]
  [(- qx px) (- qy py)])

(defn other-points
  "given two points, calculates the distance between then.
   rotate that delta rotated 90 degrees sum the original points
  that will give you the two missing points"
  [[px py :as p] [qx qy :as q]]
  (let [[a b] (delta p q)]
    [[(- px b) (+ py a)] [(- qx b) (+ qy a)]]))

(defn squares [rule points]
  (for [p points
        q points
        :when (and (not= p q) (rule p q))
        :let [[r s] (other-points p q)]
        :when (and (points r) (points s))]
    #{p q r s}))

(defn parse [path]
  (->> (c/get-input path)
       (c/to-matrix)
       (c/filter-by-value #(= \# %))
       (map key)
       (set)))

(defn part1 [file-path]
  (->> (parse file-path)
       (squares (fn [[x1 _] [x2 _]] (= x1 x2)))
       (set)
       (count)))

(t/set-test part1
            (t/is (= 1 (part1 "example-1.txt")))
            (t/is (= 1 (part1 "example-2.txt")))
            (t/is (= 1 (part1 "example-3.txt")))
            (t/is (= 1 (part1 "example-4.txt")))
            (t/is (= 2 (part1 "example-5.txt")))
            (t/is (= 2 (part1 "example-6.txt")))
            (t/is (= 2 (part1 "example-7.txt")))
            (t/is (= 2 (part1 "example-8.txt")))
            (t/is (= 5 (part1 "example-9.txt")))
            (t/is (= 30 (part1 "example-10.txt")))
            (t/is (= 359 (part1 "input.txt"))))

(defn part2 [file-path]
  (->> (parse file-path)
       (squares (fn [_ _] true))
       (set)
       (count)))

(t/set-test part2
            (t/is (= 1 (part2 "example-11.txt")))
            (t/is (= 1 (part2 "example-12.txt")))
            (t/is (= 1 (part2 "example-13.txt")))
            (t/is (= 1 (part2 "example-14.txt")))
            (t/is (= 6 (part2 "example-15.txt")))
            (t/is (= 6 (part2 "example-16.txt")))
            (t/is (= 5 (part2 "example-17.txt")))
            (t/is (= 196 (part2 "example-18.txt")))
            (t/is (= 1945 (part2 "input.txt"))))
