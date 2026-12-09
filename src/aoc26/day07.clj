(ns aoc26.day07
  (:require [core :as c]
            [clojure.string :as str]
            [clojure.test :as t]))

(defn add [[x y] [a b]] [(+ x a) (+ y b)])
(defn between [[x y] [a b]] [(quot (+ x a) 2) (quot (+ y b) 2)])

(defn parse [path]
  (->> (c/get-input path)
       (str/split-lines)
       (map (fn [line]
              (condp re-matches line
                #"(\w+) is at (\d+),(\d+)" :>> (fn [[_ w x y]] [:is w [(parse-long x) (parse-long y)]])
                #"(\w+) is ([+-]\d+),([+-]\d+) from (\w+)" :>> (fn [[_ w x y a]] [:from w a [(parse-long x) (parse-long y)]])
                #"(\w+) is between (\w+) and (\w+)" :>> (fn [[_ w a b]] [:between w a b]))))))

(defn find-in [file-path item]
  (let [step (parse file-path)]
    (loop [acc {}
           q (apply c/queue step)
           visit #{}]
      (let [s (peek q)
            sr (pop q)
            kind (first s)]
        (cond
          (acc item) (acc item)
          (visit s) [(into [] q), acc]
          (empty? q) (acc item)

          (= :is kind)
          (let [[_kind key point] s]
            (recur (assoc acc key point)
                   sr
                   #{}))

          (= :from kind)
          (let [[_kind key reference mvmt] s]
            (if-let [ref-point (acc reference)]
              (recur (assoc acc key (add ref-point mvmt))
                     sr
                     #{})
              (recur acc
                     (conj sr s)
                     (conj visit s))))

          (= :between kind)
          (let [[_kind w a b] s
                a-point (acc a)
                b-point (acc b)]
            (if (and a-point b-point)
              (recur (assoc acc w (between a-point b-point))
                     sr
                     #{})
              (recur acc
                     (conj sr s)
                     (conj visit s)))))))))

(defn part1 [file-path]
  (find-in  file-path "SHOVEL"))

(t/set-test part1
            (t/is (= [10185 13797] (part1 "example.txt")))
            (t/is (= [13594 15978] (part1 "input.txt"))))

(defn parse-equations [path]
  (->> (c/get-input path)
       (str/split-lines)
       (map (fn [line]
              (condp re-matches line
                #"(\w+) is at (\d+),(\d+)" :>>
                (fn [[_ w x y]] [[{w 1} (parse-long x)]
                                 [{w 1} (parse-long y)]])

                #"(\w+) is ([+-]\d+),([+-]\d+) from (\w+)" :>>
                (fn [[_ w x y a]] [[{w 1 a -1} (parse-long x)]
                                   [{w 1 a -1} (parse-long y)]])

                #"(\w+) is between (\w+) and (\w+)" :>>
                (fn [[_ w a b]] [[{w 2 a -1 b -1} 0]
                                 [{w 2 a -1 b -1} 0]]))))))

(defn part2 [file-path]
  (->> file-path
       (parse-equations)
       (c/transpose)
       (map c/gauss-jordan-elimination)
       (map #(get % "X"))
       (map second)))

(t/set-test part2
            (t/is (= [10536 10339] (part2 "input.txt"))))
