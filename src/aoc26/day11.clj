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

(defn inverse-of-accum
  ([_acc _assign v1 op v2 acc]
   (load-string (s/replace (str "(" op " " v1 " " v2 ")") "acc" (str acc))))

  ([_acc _assing v1 op1 v2 if v3 op2 v4 acc]
   (load-string  (s/replace (str "(" if " (" op2 " " v3 " " v4 ") (" op1 " " v1 " " v2 ")  acc)") "acc" (str acc)))))



(defn part1 [file-path]
  (->> (parse file-path)
       (reduce (fn [accc ops]
                 (apply accum (conj ops accc))) 2026)))

(t/set-test part1
            (t/is (= 3545 (part1 "example.txt")))
            (t/is (= 1097652175 (part1 "input.txt")))
            ;;
            )

(defn part2 [file-path]
  (->> (parse file-path)
       (reverse)
       (reduce (fn [acc ops]
      (->> acc
      (mapcat))
                 (map #(apply accum (conj ops %)) acc)) #{2026}))))

(t/set-test part2
            (t/is (= :boom (part2 "example.txt")))
            ; (t/is (= :boom (part2 "input.txt")))
            ;;
            )
