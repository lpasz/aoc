(ns aoc26.day08
  (:require [core :as c]
            [clojure.string :as str]
            [clojure.test :as t]))

(defn parse [p]
  (->> (c/get-input p)
       (str/split-lines)
       (map #(condp re-matches %
               #"Seed: (\w+)" :>> (fn [[_ seed]] seed)
               #"Password start: (\d+)" :>> (fn [[_ start]] (parse-long start))
               #"Password length: (\d+)" :>> (fn [[_ end]] (parse-long end))))))

(defn seeder [seed start len]
  (let [max-len (+ start len)]
    (loop [password (vec seed)
           n 0]
      (if (>= (count password) max-len)
        (->> (range start max-len)
             (map dec)
             (map password)
             (apply str))
        (recur (->> (range n max-len)
                    (take n)
                    (reverse)
                    (map dec)
                    (map password)
                    (reduce conj password))
               (inc n))))))

(defn part1 [file-path] (apply seeder (parse file-path)))

; (t/set-test part1
;             (t/is (= "dceacbed" (part1 "example.txt")))
;             (t/is (= "sdpbwhcbpghcssbw" (part1 "input.txt"))))

(defn unstep-idx [seed target-idx]
  (let [seed-size (count seed)]
    (loop [step 0
           size seed-size]
      (cond (< target-idx seed-size) (seed target-idx)
            (> size target-idx)
            (let [step-start-idx (- size step)
                  step-target-idx (- target-idx step-start-idx)
                  new-idx (- (* 2 step) 2 step-target-idx)]
              (unstep-idx seed new-idx))
            :else (recur (inc step) (+ size (inc step)))))))

; (defn part2 [file-path]
;   (let [[seed s len] (parse file-path)]
;     (seeder seed (+ 100000000000000 s) len)))

; (t/set-test part2
;             (t/is (= :boom (part2 "example.txt")))
;             (t/is (= :boom (part2 "input.txt"))))

(->> (range (+ 100000000000000 1267) (+ 100000000000000 16 1267))
     (map dec)
     (map #(unstep-idx (vec "swbchgpd") %))
     (apply str))

