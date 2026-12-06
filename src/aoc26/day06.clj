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

(t/set-test part1
            (t/is (= 6 (part1 "example.txt")))
            (t/is (= 1125 (part1 "input.txt"))))

(defn coord [g dist a b]
  (let [dist-a->b ((dist b) a)]
    (->> g
         (map (fn [[id _]]
                (let [dist-a->id ((dist a) id)
                      dist-b->id ((dist b) id)
                      x (quot (+ (- dist-a->id dist-b->id) dist-a->b) 2)
                      y (quot (- (+ dist-a->id dist-b->id) dist-a->b) 2)]
                  [id [x y]])))
         (into (sorted-map)))))

(defn sub [[x y] [a b]] [(- x a) (- y b)])
(defn rev [[x y]] [(- x) (- y)])
(defn add [[x y] [a b]] [(+ x a) (+ b y)])

(defn diff-when-correct [m refs]
  (let [diffs (map (fn [[id pos]] (sub (m id) pos)) refs)]
    (when (apply = diffs)
      (first diffs))))

(defn part2 [file-path refs coord-of]
  (let [g (to-graph file-path)
        corners (corners g)
        dist (into {} (map (fn [c] [c (c/dijkstra-shortest g c)]) corners))
        ;; You will have to find which ones works, and the diff is the same for all
        ;; I was lucky it was the same for example and input
        [_a b
         _c d] (sort-by #((dist (first corners)) %) corners)
        coord (coord g dist d b)]
    (when-let [diff (diff-when-correct coord refs)]
      (add (coord coord-of) (rev diff)))))

(t/set-test part2
            (t/is (= [12 22]
                     (part2 "example.txt"
                            {1 [11 20] 2 [10 22] 3 [12 20]}
                            7)))
            (t/is (= [43 57]
                     (part2 "input.txt"
                            {1 [47 30] 2 [29 59] 3 [56 35]}
                            2026))))

