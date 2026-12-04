(ns aoc22.day07
  (:require [clojure.test :as t]
            [core :as c]
            [clojure.string :as s]))

(defn parse [line]
  (cond (s/starts-with? line "cd") (s/replace line #"(cd.|\n)" "")
        (s/starts-with? line "ls") (reduce #(if (not-empty %2)
                                              (+ %1 (Integer/parseInt %2))
                                              %1)
                                           0
                                           (s/split line #"[^0-9]"))))

(defn cmds [text]
  (->> (s/split text #"\$ ")
       (keep not-empty)
       (map parse)))

(defn add-to-folders [fs cd cmd]
  (loop [cd cd fs fs]
    (if (not-empty cd)
      (recur (drop-last cd)
             (update fs (s/join "/" cd) #(if (nil? %)
                                           cmd
                                           (+ cmd %))))
      fs)))

(defn fs [text]
  (->> (cmds text)
       (reduce (fn [[cd fs] cmd]
                 (cond
                   (number? cmd) [cd (add-to-folders fs cd cmd)]
                   (= ".." cmd)  [(into [] (drop-last cd)) fs]
                   (string? cmd) [(conj cd cmd) fs]))
               [[] {}])
       (second)))

(defn part1 [text]
  (->> (fs text)
       (vals)
       (filter number?)
       (filter #(>= 100000 %))
       (apply +)))

(t/set-test part1
            (t/is (= 95437 (part1 (c/get-input "example.txt"))))
            (t/is (= 1306611 (part1 (c/get-input "input.txt")))))

(def total-space 70000000)
(def space-req 30000000)

(defn part2 [text]
  (let [fs (fs text)
        used-space (fs "/")
        remaining-space (- total-space used-space)
        need-delete-at-least (- space-req remaining-space)]
    (->> fs
         (vals)
         (filter #(> % need-delete-at-least))
         (sort)
         (first))))

(t/set-test part2
            (t/is (= 24933642 (part2 (c/get-input "example.txt"))))
            (t/is (= 13210366 (part2 (c/get-input "input.txt")))))



