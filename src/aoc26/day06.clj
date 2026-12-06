(ns aoc26.day06
  (:require [core :as c]
            [clojure.test :as t]
            [clojure.string :as s]))

(defn to-graph [file-path]
  (->> (c/get-input file-path)
       (s/split-lines)
       (map c/extract-natural-numbers)
       (reduce
        (fn [acc [h & ts]]
          (->> ts
               (reduce
                (fn [acc t]
                  (-> acc
                      (update h (fnil assoc {}) t 1)
                      (update t (fnil assoc {}) h 1)))
                acc)))
        {})))

(defn corners [g]
  (map key (filter #(= 2 (count (val %))) g)))

(defn middles [g]
  (map key (filter #(= 4 (count (val %))) g)))

(defn part1 [file-path]
  (let [g (to-graph file-path)
        corners (corners g)
        middles (middles g)
        [c1 c2 c3 c4] (map #(c/dijkstra-shortest g %) corners)]
    (first (filter #(= (c1 %) (c2 %) (c3 %) (c4 %)) middles))))

; (t/set-test part1
;             (t/is (= 6 (part1 "example.txt")))
;             (t/is (= 1125 (part1 "input.txt"))))

(defn part2 [file-path]
  (let [g (to-graph file-path)
        corners (corners g)
        dist (into {} (map (fn [c] [c (c/dijkstra-shortest g c)]) corners))
        [a b c d] (sort-by #((dist (first corners)) %) corners)
        dist-a->b ((dist b) a)]
    (->> g
         (map (fn [[id _]]
                (let [dist-a->id ((dist a) id)
                      dist-b->id ((dist b) id)
                      x (quot (+ (- dist-a->id dist-b->id) dist-a->b) 2)
                      y (quot (- (+ dist-a->id dist-b->id) dist-a->b) 2)]
                  [[x y] id])))
         (into (sorted-map)))))

(t/set-test part2
            (t/is (= :boom (part2 "example.txt"))))
            ; (t/is (= :boom (part2 "input.txt"))))

