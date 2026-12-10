(ns aoc26.day10
  (:require [core :as c]
            [clojure.string :as str]
            [clojure.test :as t]
            [clojure.string :as s]))

(defn part1 [file-path]
  (let [mtxs (-> (c/get-input file-path)
                 (str/split #"\n\n"))
        mtxs (->> mtxs
                  (map s/split-lines)
                  (map seq)
                  (map c/transpose)
                  (mapcat (fn [tmtx]
                            (->> tmtx
                                 (partition-by (fn [line] (every? #(= \# %) line))))))
                  (map c/transpose)
                  (c/reject (fn [mtx] (every? #(= [\#] %) mtx)))
                  (map c/to-matrix))]
    mtxs))

(t/set-test part1
            (t/is (= :boom (part1 "example.txt")))
            ; (t/is (= :boom (part1 "input.txt")))
            ;
            )

; (defn part2 [file-path] :part2)

; (t/set-test part2
;             (t/is (= :boom (part2 "example.txt")))
;             (t/is (= :boom (part2 "input.txt"))))
