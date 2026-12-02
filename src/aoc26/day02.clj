(ns aoc26.day02
  (:require [core :as c]
            [clojure.test :as t]))

(def colors {\r :red \o  :orange \y :yellow \g :green \b :blue \v :violet})
(def rep-colors (cycle (vals colors)))

(defn- run-prog [prog]
  (loop  [cs (rest rep-colors)
          prog (map colors prog)
          idx 1]
    (cond (empty? prog) (dec idx)
          (= (first cs) (first prog)) (recur (rest cs) (rest prog) (inc idx))
          :else  (recur (rest cs) prog (inc idx)))))

(defn part1 [file-path]
  (run-prog (c/get-input file-path)))

(t/set-test part1
            (t/is (= 3963 (part1 "input.txt")))
            (t/is (= 16 (run-prog "obbvb")))
            (t/is (= 11 (run-prog "roygbv")))
            (t/is (= 30 (run-prog "vbgyor")))
            (t/is (= 35 (run-prog "vvvvvv"))))

(defn reord [input]
  (let [reord (sort-by {\r 0 \o 5 \y 4 \g 3 \b 2 \v 1} input)]
    (run-prog reord)))

(defn part2 [file-path]
  (let [input (c/get-input file-path)]
    (reord input)))

(t/set-test part2
            (t/is (= 6427 (part2 "input.txt")))
            (t/is (= 33 (reord "vrvbvg")))
            (t/is (= 55 (reord "groovyyoyo")))
            (t/is (= 103 (reord "roygbvroygbvroygbv"))))
