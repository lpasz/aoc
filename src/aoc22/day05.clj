(ns aoc22.day05
  (:require [clojure.test :as t]
            [core :as c]
            [clojure.string :as s]))

(defn transpose [matrix] (apply map vector matrix))

(defn parse-stacks [stacks]
  (->> (s/split stacks #"\n")
       (map seq)
       (transpose)
       (map reverse)
       (filter #(not= (first %) \space))
       (reduce (fn [acc stack]
                 (assoc acc
                        (Integer/parseInt (str (first stack)))
                        (->> stack
                             rest
                             reverse
                             (filter #(not= % \space)))))
               (sorted-map))))

(defn parse-moves [moves]
  (->> (s/split moves #"[^0-9]")
       (filter not-empty)
       (map #(Integer/parseInt %))
       (partition 3)))

(defn parse-input [[stacks moves]] [(parse-stacks stacks) (parse-moves moves)])

(defn move-n-stacks-from-to-with [stacks [quant from to] mover]
  (-> stacks
      (update from #(drop quant %))
      (update to #(concat (mover quant (stacks from)) %))))

(defn do-calc [mover [stacks moves]]
  (reduce #(move-n-stacks-from-to-with %1 %2 mover) stacks moves))

(defn calc [text mover]
  (->> (s/split text #"\n\n")
       (parse-input)
       (do-calc mover)
       (vals)
       (map first)
       (apply str)))

(defn part1 [text] (calc text #(reverse (take %1 %2))))

(t/set-test part1
            (t/is (= "CMZ" (part1 (c/get-input "example.txt"))))
            (t/is (= "PSNRGBTFT" (part1 (c/get-input "input.txt")))))
(defn part2 [text] (calc text take))

(t/set-test part2
            (t/is (= "MCD" (part2 (c/get-input "example.txt"))))
            (t/is (= "BNTZFPMMW" (part2 (c/get-input "input.txt")))))

