(ns aoc26.day10
  (:require [core :as c]
            [clojure.test :as t]
            [clojure.string :as s]))

(defn parse [file-path]
  (let [mtxs (-> (c/get-input file-path)
                 (s/split #"\n\n"))]
    (->> mtxs
         (map s/split-lines)
         (map seq)
         (map c/transpose)
         (map  (fn [tmtx]
                 (->> tmtx
                      (partition-by (fn [line] (every? #(= \# %) line)))
                      (map c/transpose)
                      (c/reject (fn [mtx] (every? #(= [\#] %) mtx)))
                      (map c/to-matrix)
                      (map (fn [mtx] (c/filter-by-value #(not= \# %) mtx)))
                      (map #(into (sorted-map) %))))))))

(defn part1 [file-path]
  (->> file-path
       (parse)
       (map (fn [mtxs]
              (->> mtxs
                   (map (fn [m]
                          (let [robot-coord (->> m (c/filter-by-value #(= \@ %)) (ffirst))
                                shelter-coord (->> m (c/filter-by-value #(= \S %)) (ffirst))
                                g (c/matrix-to-unweighted-graph m some?)]
                            ((c/unweighted-graph-distances g robot-coord) shelter-coord))))
                   (c/sum))))
       (c/product)))

(t/set-test part1
            (t/is (= 48384 (part1 "example.txt")))
            (t/is (= 57388498944 (part1 "input.txt")))
            ;
            )

(defn can-move? [g from to]
  (contains? (g from) to))

(defn broadcast [curr-coords gs]
  (for [dir [:up :down :left :right]]
    (mapv
     (fn [g coord]
       (let [target (c/move dir coord)]
         (if (can-move? g coord target)
           target
           coord)))
     gs
     curr-coords)))

(defn travel-together [gs]
  (let [start-coords (mapv first gs)
        finish-coords (mapv second gs)
        gs (mapv #(% 2) gs)]
    (loop [visited #{start-coords}
           current-coords  #{start-coords}
           steps 0]
      (cond
        (current-coords  finish-coords) steps
        (empty? current-coords) nil
        :else (let [nexts (->> current-coords
                               (mapcat #(broadcast % gs))
                               (remove visited)
                               (set))]
                (recur (into visited nexts) nexts (inc steps)))))))

(defn part2 [file-path]
  (->> file-path
       (parse)
       (map (fn [mtxs]
              (->> mtxs
                   (map (fn [m]
                          (let [robot-coord (->> m (c/filter-by-value #(= \@ %)) (ffirst))
                                shelter-coord (->> m (c/filter-by-value #(= \S %)) (ffirst))
                                g (c/matrix-to-unweighted-graph m some?)]
                            [robot-coord shelter-coord g])))
                   (vec)
                   (travel-together))))
       (c/product)))

(t/set-test part2
            (t/is (= 11424 (part2 "example.txt")))
            (t/is (= :boom (part2 "input.txt"))))
