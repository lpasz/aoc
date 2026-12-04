(ns aoc24.day08
  (:require [clojure.test :as t]
            [core :as c]))

(defn antinodes [p1 p2]
  (let [[x1 _y1] p1
        [x2 _y2] p2
        {:keys [slope]} (c/compute-line p1 p2)
        dx  (abs (- x1 x2))
        dx1 (+ (max x1 x2) dx)
        dx2 (- (min x1 x2) dx)]
    [(c/compute-point-for-x p1 slope dx1)
     (c/compute-point-for-x p1 slope dx2)]))

(defn part1 [file]
  (let [mtx (c/to-matrix (c/get-input file))
        antenas (->> mtx
                     (c/filter-by-value #(not= \. %))
                     (group-by second)
                     (map (fn [[k v]] [k (map first v)]))
                     (into {}))]
    (->> (vals antenas)
         (mapcat #(c/unique-combinations % %))
         (mapcat (fn [[p1 p2]] (antinodes p1 p2)))
         (filter #(contains? mtx %))
         (set)
         (count))))

(t/set-test part1
            (t/is (= 259 (part1 "input.txt")))
            (t/is (= 14 (part1 "example.txt"))))

(defn antinodes-t [p1 p2 mtx]
  (let [[x1 _y1] p1
        [x2 _y2] p2
        {:keys [slope]} (c/compute-line p1 p2)
        dx  (abs (- x1 x2))
        dx1 #(+ (max x1 x2) (* % dx))
        dx2 #(- (min x1 x2) (* % dx))]
    (map (fn [dx]
           (->> (iterate inc 1)
                (map dx)
                (map #(c/compute-point-for-x p1 slope %))
                (take-while #(contains? mtx %)))) [dx1 dx2])))

(defn part2 [file]
  (let [mtx (c/to-matrix (c/get-input file))
        all-antenas (c/filter-by-value #(not= \. %) mtx)
        antenas (reduce (fn [acc [coord antena]]
                          (update acc antena #(conj (or % []) coord)))
                        {} all-antenas)]
    (->> (vals antenas)
         (mapcat #(c/unique-combinations % %))
         (mapcat (fn [[p1 p2]] (antinodes-t p1 p2 mtx)))
         (mapcat identity)
         (concat (map first all-antenas))
         (set)
         (count))))

(t/set-test part2
            (t/is (= 927 (part2 "input.txt")))
            (t/is (= 34 (part2 "example.txt"))))



