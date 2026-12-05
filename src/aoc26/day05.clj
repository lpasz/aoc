(ns aoc26.day05
  (:require [core :as c]
            [clojure.string :as s]
            [clojure.test :as t]))

(defn zero [num]
  (if (= "" num)
    "0"
    num))

(defn to-instruct [s num]
  (let [num (zero num)]
    (condp re-matches s
      #"\[oct\]" (format "%o" (parse-long num))
      #"\[bksp\]" (apply str (butlast num))
      #"\[(\d)\-\>(\d)\]" :>> (fn [[_ n1 n2]] (s/replace num n1 n2))
      #"\[\*(\d)\]" :>> (fn [[_ n]] (str (* (parse-long num) (parse-long n))))
      #"\[/(\d)\]" :>> (fn [[_ n]]  (str (quot (parse-long num) (parse-long n))))
      #"\[(\d)\]" :>> (fn [[_ n]] (str num n)))))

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

(defn to-instruct-cap [rule num0]
  (let [num1 (zero (to-instruct rule num0))]
    (if (> (parse-long num1) 9999) num0 num1)))

(defn part2 [file-path]
  (let [rules (->> (c/get-input file-path)
                   (re-seq #"\[oct\]|\[\d\]|\[\d\-\>\d\]|\[bksp\]|\[\*\d\]|\[/\d\]"))
        queue (conj clojure.lang.PersistentQueue/EMPTY "0")]
    (loop [visited #{}
           q queue]
      (let [head (peek q)
            tail (pop q)]
        (cond
          (empty? q) (->> visited (map parse-long) (set) (c/sum))
          (visited head) (recur visited (pop q))
          :else (recur (conj visited head)
                       (apply conj tail (->>
                                    rules
                                    (map #(to-instruct-cap % head)) (c/reject visited)))))))))

(t/set-test part1
            (t/is (= 4268 (part1 "example.txt")))
            (t/is (= 18997 (part1 "input.txt"))))

(t/set-test part2
            (t/is (= 35332647 (part2 "example.txt"))))
            (t/is (= 41593922 (part2 "input.txt"))))

