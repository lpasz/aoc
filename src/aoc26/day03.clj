(ns aoc26.day03
  (:require [core :as c]
            [clojure.string :as str]
            [clojure.test :as t]))

(defn square [[x y] size]
  #{[x y]
    [(+ x size) y]
    [x (+ y size)]
    [(+ x size) (+ y size)]})

(defn square? [point size mtx]
  (every? #(= \# %) (map mtx (square point size))))

(defn part1 [file-path]
  (let [mtx (->> file-path (c/get-input) (c/to-matrix))
        [[lx _ly] _] (last mtx)]
    (->> (range 1 (inc lx))
         (reduce (fn [acc square-size]
                   (->> mtx
                        (c/filter-by-value #(= \# %))
                        (reduce (fn [acc [point type]]
                                  (cond
                                    (not= type \#) acc
                                    (square? point square-size mtx) (conj acc (square point square-size))
                                    :else acc))
                                acc)))
                 #{})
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

(defn part2 [file-path] :part2)

(t/set-test part2
            (t/is (= :boom (part2 "example.txt")))
            (t/is (= :boom (part2 "input.txt"))))
