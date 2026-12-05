(ns aoc26.day05
  (:require [core :as c]
            [clojure.string :as s]
            [clojure.test :as t]))

(defn to-instruct [s acc]
  (let [acc (if (= "" acc) "0" acc)]
    (condp re-matches s
      #"\[oct\]" (format "%o" (parse-long acc))
      #"\[bksp\]" (apply str (butlast acc))
      #"\[(\d)\-\>(\d)\]" :>> (fn [[_ n1 n2]] (s/replace acc n1 n2))
      #"\[\*(\d)\]" :>> (fn [[_ n]] (str (* (parse-long acc) (parse-long n))))
      #"\[/(\d)\]" :>> (fn [[_ n]]  (str (quot (parse-long acc) (parse-long n))))
      #"\[(\d)\]" :>> (fn [[_ n]] (str acc n)))))

(defn part1 [file-path]
  (->> (c/get-input file-path)
       (re-seq #"\[oct\]|\[\d\]|\[\d\-\>\d\]|\[bksp\]|\[\*\d\]|\[/\d\]")
       ((fn [x] (concat (c/cartesian-product [x])
                        (c/cartesian-product [x x])
                        (c/cartesian-product [x x x]))))
       (map (fn [insts]
              (->> insts
                   (reduce (fn [acc x] (to-instruct x acc)) "0"))))
       (c/reject #(= "" %))
       (map parse-long)
       (set)
       (c/sum)))

; (t/set-test part1
;             (t/is (= :boom (part1 "example.txt"))))
;             ; (t/is (= :boom (part1 "input.txt"))))

; (defn part2 [file-path] :part2)

; (t/set-test part2
;             (t/is (= :boom (part2 "example.txt")))
;             (t/is (= :boom (part2 "input.txt"))))

(part1 "input.txt")
