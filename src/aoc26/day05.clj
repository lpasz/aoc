(ns aoc26.day05
  (:require [core :as c]
            [clojure.test :as t]))

(defn to-instruct [s]
  (condp re-matches s
    #"\[oct\]" (fn [x] (format "%o" (parse-long x)))
    #"\[bksp\]" (fn [x] (apply str (butlast x)))
    #"\[\*\d\]" :>> (fn [[_ n]] (fn [x] (str (* (parse-long x) n))))
    #"\[/\d\]" :>> (fn [[_ n]] (fn [x] (str (quot (parse-long x) n))))
    #"\[\d\]" :>> (fn [[_ n]] (fn [x] (str x n)))))

(defn part1 [file-path]
  (->> (c/get-input file-path)
       (re-seq #"\[oct\]|\[\d\]|\[\d\-\>\d\]|\[bksp\]|\[\*\d\]|\[/\d\]")
       ((fn [x] (concat x (c/cartesian-product [x x]) (c/cartesian-product [x x x]))))
       (map (fn [insts]
              (->> insts
                   (c/insp)
                   (reduce (fn [acc x] ((to-instruct x) (if (= "" acc) "0" acc))) "0"))))))

(t/set-test part1
            (t/is (= :boom (part1 "example.txt"))))
            ; (t/is (= :boom (part1 "input.txt"))))

; (defn part2 [file-path] :part2)

; (t/set-test part2
;             (t/is (= :boom (part2 "example.txt")))
;             (t/is (= :boom (part2 "input.txt"))))

(part1 "example.txt")
