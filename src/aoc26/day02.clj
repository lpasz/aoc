(ns aoc26.day02
  (:require [core :as c]
            [clojure.test :as t]))

(def sorter {\r 0 \v 1 \b 2 \g 3 \y 4 \o 5})

(defn- travel-robot [prog]
  (loop  [[c & cs] (cycle "oygbvr")
          [p & ps :as prog] prog
          dist 0]
    (cond (empty? prog) dist
          (= c p) (recur cs ps (inc dist))
          :else  (recur cs prog (inc dist)))))

(defn part1 [file-path]
  (->> file-path (c/get-input) (travel-robot)))

(defn part2 [file-path]
  (->> file-path (c/get-input) (sort-by sorter) (travel-robot)))

(t/set-test part1
            (t/is (= 3963 (part1 "input.txt")))
            (t/is (= 16 (travel-robot "obbvb")))
            (t/is (= 11 (travel-robot "roygbv")))
            (t/is (= 30 (travel-robot "vbgyor")))
            (t/is (= 35 (travel-robot "vvvvvv"))))

(t/set-test part2
            (t/is (= 6427 (part2 "input.txt")))
            (t/is (= 33 (travel-robot (sort-by sorter "vrvbvg"))))
            (t/is (= 55 (travel-robot (sort-by sorter "groovyyoyo"))))
            (t/is (= 103 (travel-robot (sort-by sorter "roygbvroygbvroygbv")))))
