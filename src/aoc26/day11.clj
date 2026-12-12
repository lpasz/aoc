(ns aoc26.day11
  (:require [core :as c]
            [clojure.test :as t]
            [clojure.string :as s]))

(defn parse [file]
  (->> (c/get-input file)
       (s/split-lines)
       (map #(s/split % #" "))))

(defn result-produced-by-input
  ([input instructions]
   (reduce (fn [accc ops] (apply result-produced-by-input (conj ops accc))) input instructions))

  ([_acc _assign v1 op v2 acc]
   (load-string (s/replace (str "(" op " " v1 " " v2 ")") "acc" (str acc))))

  ([_acc _assing v1 op1 v2 if v3 op2 v4 acc]
   (load-string  (s/replace (str "(" if " (" op2 " " v3 " " v4 ") (" op1 " " v1 " " v2 ")  acc)") "acc" (str acc)))))

(defn part1 [file-path] (result-produced-by-input 2026 (parse file-path)))

(t/set-test part1
            (t/is (= 3545 (part1 "example.txt")))
            (t/is (= 9104620 (part1 "input.txt"))))

(defn count-range [[rs re]] (- (inc re) rs))

(defn non-empty-range [[rs re]]
  (when (<= rs re) [[rs re]]))

(defn merge-ranges [ranges]
  (->> (sort ranges)
       (reduce (fn [acc [larger-start larger-end]]
                 (if-let [[lower-start lower-end] (peek acc)]
                   (if (<= larger-start (inc lower-end))
                     (conj (pop acc) [lower-start (max lower-end larger-end)])
                     (conj acc [larger-start larger-end]))
                   [[larger-start larger-end]])) [])))

(defn inputs-that-produce-result
  ([result instructions] (reduce
                          (fn [acc ops]
                            (->> acc
                                 (mapcat #(apply inputs-that-produce-result (conj ops %)))
                                 (merge-ranges)))
                          [[result result]] instructions))

  ([_acc _assign v1 op v2 [rs re]]
   (case op
     "+" [[(- rs (parse-long v2)) (- re (parse-long v2))]]
     "-" [[(- (parse-long v1) re) (- (parse-long v1) rs)]]))

  ([acc assign v1 op1 v2 _if _v3 op2 v4 [rs re :as result]]
   (let [target (parse-long v4)
         [[is ie]] (inputs-that-produce-result acc assign v1 op1 v2 result)]
     (case op2

       ">" (concat (non-empty-range [(max is (inc target)) ie])
                   (non-empty-range [rs (min re target)]))

       "<" (concat (non-empty-range [is (min ie (dec target))])
                   (non-empty-range [(max rs target) re]))))))

(defn part2 [file-path]
  (->> (parse file-path)
       (reverse)
       (inputs-that-produce-result 2026)
       (map count-range)
       (c/sum)))

(t/set-test part2
            (t/is (= 40 (part2 "example.txt")))
            (t/is (= 165945186121400 (part2 "input.txt"))))
