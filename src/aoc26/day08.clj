(ns aoc26.day08
  (:require [core :as c]
            [clojure.string :as str]
            [clojure.test :as t]))

(defn part1 [file-path] :part1)

(defn)

(t/set-test part1
            (t/is (= :boom (part1 "example.txt")))
            (t/is (= :boom (part1 "input.txt"))))

(defn part2 [file-path] :part2)

(t/set-test part2
            (t/is (= :boom (part2 "example.txt")))
            (t/is (= :boom (part2 "input.txt"))))

; Seed: abcde
; Password start: 60
; Password length: 8
;
(defn seeder [seed stop]
  (loop [password (vec seed)
         n 0]
    (c/insp {:password (apply str password)
             :n n})
    (if (>= (count password) stop)
      password
      (recur (->> (range n 68)
                  (take n)
                  (reverse)
                  (map dec)
                  (map password)
                  (c/tap [c] (c/insp {:adds (apply str c)}))
                  (reduce conj password)
                  ; (c/tap [c] (c/insp {:after (apply str c)}))
;;
                  )
             (inc n)))))

(let [seeder (seeder "abcde" 68)]
  (apply str (vals seeder)))


