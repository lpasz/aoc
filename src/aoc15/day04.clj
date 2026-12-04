(ns aoc15.day04
  (:require [clojure.test :as t]
            [clojure.string :as s]
            [core :as c]))

(defn md5-starts-with? [text start-with? i]
  (-> (str text i)
      (c/md5)
      (s/starts-with? start-with?)))

(defn first-int-to-start-with [text start-with?]
  (->> (range)
       (filter (partial md5-starts-with? text start-with?))
       (first)))

(defn part1 [text]
  (first-int-to-start-with text "00000"))

(t/set-test part1
            (t/is (= 117946 (part1 "ckczppom"))))

(defn part2 [text]
  (first-int-to-start-with text "000000"))

(t/set-test part2
            (t/is (= 3938038 (part2 "ckczppom"))))

