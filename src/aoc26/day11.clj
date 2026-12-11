(ns aoc26.day11
  (:require [core :as c]
            [clojure.test :as t]
            [clojure.string :as s]))

(defn parse [file]
  (->> (c/get-input file)
       (s/split-lines)
       (map #(s/split % #" "))))

(defn accum
  ([_acc _assign v1 op v2 acc]
   (load-string (s/replace (str "(" op " " v1 " " v2 ")") "acc" (str acc))))

  ([_acc _assing v1 op1 v2 if v3 op2 v4 acc]
   (load-string  (s/replace (str "(" if " (" op2 " " v3 " " v4 ") (" op1 " " v1 " " v2 ")  acc)") "acc" (str acc)))))

(defn non-empty-range [[rs re]]
  (when (<= rs re) [[rs re]]))

(defn inverse-of-accum
  ([_acc _assign v1 op v2 [rs re]]
   (if (= "+" op)
     [[(- rs (parse-long v2)) (- re (parse-long v2))]]
     [[(- (parse-long v1) re) (- (parse-long v1) rs)]]))

  ([acc assign v1 op1 v2 _if _v3 op2 v4 [rs re :as result]]
   (let [target (parse-long v4)
         [[is ie]] (inverse-of-accum acc assign v1 op1 v2 result)]
     (if (= ">" op2)
       (concat (non-empty-range [(max is (inc target)) ie])
               (non-empty-range [rs (min re target)]))
       (concat (non-empty-range [is (min ie (dec target))])
               (non-empty-range [(max rs target) re]))))))

(defn merge-ranges [ranges]
  (->> (sort ranges)
       (reduce (fn [acc [larger-start larger-end]]
                 (if-let [[lower-start lower-end] (peek acc)]
                   (if (<= larger-start (inc lower-end))
                     (conj (pop acc) [lower-start (max lower-end larger-end)])
                     (conj acc [larger-start larger-end]))
                   [[larger-start larger-end]])) [])))

(defn part1 [file-path]
  (->> (parse file-path)
       (reduce (fn [accc ops]
                 (apply accum (conj ops accc))) 2026)))

(t/set-test part1
            (t/is (= 3545 (part1 "example.txt")))
            (t/is (= 9104620 (part1 "input.txt")))
            ;;
            )
(defn part2 [file-path]
  (->> (parse file-path)
       (reverse)
       (reduce
        (fn [acc ops]
          (->> acc
               (mapcat #(apply inverse-of-accum (conj ops %)))
               (merge-ranges)))
        [[2026 2026]])
       (map (fn [[rs re]] (inc (- re rs))))
       (c/sum)))

(t/set-test part2
            (t/is (= 40 (part2 "example.txt")))
            (t/is (= 165945186121400 (part2 "input.txt")))
            ;;
            )
