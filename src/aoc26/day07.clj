(ns aoc26.day07
  (:require [core :as c]
            [clojure.string :as str]
            [clojure.test :as t]))

(defn parse [path]
  (->> (c/get-input path)
       (str/split-lines)
       (map (fn [line]
              (condp re-matches line
                #"(\w+) is at (\d+),(\d+)" :>> (fn [[_ w x y]] [:is w [(parse-long x) (parse-long y)]])
                #"(\w+) is ([+-]\d+),([+-]\d+) from (\w+)" :>> (fn [[_ w x y a]] [:from w a [(parse-long x) (parse-long y)]])
                #"(\w+) is between (\w+) and (\w+)" :>> (fn [[_ w a b]] [:between w a b]))))))

(defn add [[x y] [a b]] [(+ x a) (+ y b)])
(defn between [[x y] [a b]] [(quot (+ x a) 2) (quot (+ y b) 2)])

(defn part1 [file-path]
  (let [step (parse file-path)]
    (loop [acc {}
           q (apply c/queue step)]
      (c/insp [acc q])
      (let [s (peek q)
            sr (pop q)
            kind (first s)]
        (cond
          (empty? q) acc

          (= :is kind)
          (let [[key point] (pop s)]
            (recur (assoc acc key point) sr))

          (= :from kind)
          (let [[key reference mvmt] (pop s)]
            (if-let [ref-point (acc reference)]
              (recur (assoc acc key (add ref-point mvmt)) sr)
              (recur acc (conj sr s))))

          (= :between kind)
          (let [[w a b] (pop s)
                a-point (acc a)
                b-point (acc b)]
            (if (and a-point b-point)
              (recur (assoc acc w (between a b)) sr)
              (recur acc (conj sr s))))
            ;;
          )))))

(t/set-test part1
            (t/is (= :boom (part1 "example.txt"))))
            ; (t/is (= :boom (part1 "input.txt"))))

; (defn part2 [file-path] :part2)

; (t/set-test part2
;             (t/is (= :boom (part2 "example.txt")))
;             (t/is (= :boom (part2 "input.txt"))))

; A is at 10606,13707
; B is +17,-161 from A
; C is -91,+60 from D
; E is at 10379,13888
; G is +0,-0 from H
; SHOVEL is between F and C
; F is at 9960,13817
; D is between E and B



