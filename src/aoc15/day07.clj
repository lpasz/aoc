(ns aoc15.day07
  (:require [clojure.test :as t]
            [core :as c]))

(defn parse-input [file]
  (->> (re-seq #"(.*) -> (.*)" (c/get-input file))
       (map rest)
       (map (fn [[input output]]
              (condp re-matches input
                #"\d+" [:VALUE (parse-long input) output]
                #"\w+" [:VALUEI input output]
                #"(\d+) AND (\w+)" :>> (fn [[_ n w]] [:ANDI (parse-long n) w output])
                #"(\w+) AND (\w+)" :>> (fn [[_ a b]] [:AND a b output])
                #"(\w+) OR (\w+)" :>> (fn [[_ a b]] [:OR a b output])
                #"(\w+) RSHIFT (\d+)" :>> (fn [[_ a n]] [:RSHIFT a (parse-long n) output])
                #"(\w+) LSHIFT (\d+)" :>> (fn [[_ a n]] [:LSHIFT a (parse-long n) output])
                #"NOT (\w+)" :>> (fn [[_ a]] [:NOT a output]))))))

(defn part1 [file]
  (loop [acc (sorted-map)
         values (parse-input file)]
    (let [acc1 (reduce (fn [acc [op v1 v2 v3]]
                         (case op
                           :VALUE (assoc acc v2 v1)
                           :VALUEI (if (contains? acc v1)
                                     (assoc acc v2 (acc v1))
                                     acc)
                           :AND (if (and (contains? acc v1) (contains? acc v2))
                                  (assoc acc v3 (bit-and (acc v1) (acc v2)))
                                  acc)
                           :ANDI (if (contains? acc v2)
                                   (assoc acc v3 (bit-and v1 (acc v2)))
                                   acc)
                           :OR (if (and (contains? acc v1) (contains? acc v2))
                                 (assoc acc v3 (bit-or (acc v1) (acc v2)))
                                 acc)
                           :RSHIFT (if (contains? acc v1)
                                     (assoc acc v3 (bit-shift-right (acc v1) v2))
                                     acc)
                           :LSHIFT (if (contains? acc v1)
                                     (assoc acc v3 (bit-shift-left (acc v1) v2))
                                     acc)
                           :NOT (if (contains? acc v1)
                                  (assoc acc v2 (bit-and (bit-not (acc v1)) 16rFFFF))
                                  acc)))
                       acc
                       values)]
      (if (= acc acc1)
        (acc "a")
        (recur acc1 values)))))

(t/set-test part1
            (t/is (= 956 (part1 "input.txt"))))

(def part2 part1)

(t/set-test part2
            (t/is (= 40149 (part2 "input-with-a.txt"))))
