(ns aoc26.day03
  (:require [core :as c]
            [clojure.test :as t]))

(defn square [[x y] size]
  #{[x y]
    [(+ x size) y]
    [x (+ y size)]
    [(+ x size) (+ y size)]})

(defn square? [point size mtx]
  (every? #(= \# %) (map mtx (square point size))))

(defn acc-square-of-size  [square-size acc mtx]
  (reduce
   (fn [acc [point type]]
     (cond
       (not= type \#) acc
       (square? point square-size mtx) (conj acc (square point square-size))
       :else acc))
   acc
   mtx))

(defn acc-square-of-sizes [mtx square-sizes]
  (reduce
   (fn [acc square-size]
     (->> mtx
          (c/filter-by-value #(= \# %))
          (acc-square-of-size square-size acc)))
   #{}
   square-sizes))

(defn part1 [file-path]
  (let [mtx (->> file-path (c/get-input) (c/to-matrix))
        lx (ffirst (last mtx))]
    (->> (range 1 (inc lx))
         (acc-square-of-sizes mtx)
         (count))))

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

(defn other-points
  "gives the two other points of this square"
  [[px py] [qx qy]]
  (let [[a b] [(- qx px) (- qy py)]]
    [[(- px b) (+ py a)] [(- qx b) (+ qy a)]]))

(defn rot-squares [points]
  (for [p points
        q points
        :when (not= p q)
        :let [[r s] (other-points p q)]
        :when (and (points r) (points s))]
    #{p q r s}))

(defn part2 [file-path]
  (->> file-path
       (c/get-input)
       (c/to-matrix)
       (c/filter-by-value #(= \# %))
       (map key)
       (set)
       (rot-squares)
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
