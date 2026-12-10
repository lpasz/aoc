(ns aoc26.day10
  (:require [core :as c]
            [clojure.test :as t]
            [clojure.string :as s]))

(defn part1 [file-path]
  (let [mtxs (-> (c/get-input file-path)
                 (s/split #"\n\n"))
        mtxs-groups (->> mtxs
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
                                     (map #(into (sorted-map) %))))))]
    (->> mtxs-groups
         (map (fn [mtxs]
                (->> mtxs
                     (map (fn [m]
                            (let [robot-coord (->> m (c/filter-by-value #(= \@ %)) (ffirst))
                                  shelter-coord (->> m (c/filter-by-value #(= \S %)) (ffirst))
                                  g (c/matrix-to-unweighted-graph m)]
                              ((c/unweighted-graph-distances g robot-coord) shelter-coord))))
                     (c/sum))))
         (c/product))))

(t/set-test part1
            (t/is (= 48384 (part1 "example.txt")))
            (t/is (= 57388498944 (part1 "input.txt")))
            ;
            )

; (defn part2 [file-path] :part2)

; (t/set-test part2
;             (t/is (= :boom (part2 "example.txt")))
;             (t/is (= :boom (part2 "input.txt"))))
