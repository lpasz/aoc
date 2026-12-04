(ns aoc22.day11
  (:require [clojure.test :as t]
            [core :as c]
            [clojure.string :as s]))

(defn to-int [i] (Integer/parseInt i))

(defn parse-starting-items [starting-items]
  (->> (s/split (last (s/split starting-items #": ")) #", ")
       (map to-int)
       (into [])))

(defn parse-operation [operation]
  (-> (str "(fn [old] ("
           (s/replace operation #"Operation: new = old " "")
           " old ))")
      (read-string)
      (eval)))

(defn parse-test [test]
  (let [tests (-> (apply str test) (s/replace #"[^0-9]+" ",") (s/split #","))
        [divisible-for m1 m2] (->> tests (drop 1) (map to-int))]
    {:test #(if (zero? (rem % divisible-for)) m1 m2)
     :divisible-for divisible-for}))

(defn parse-line [line]
  (let [[_ starting-items operation & test] (s/split-lines line)]
    (merge {:items (parse-starting-items starting-items)
            :operation (parse-operation operation)
            :inspected 0}
           (parse-test test))))

(defn parse-input [text]
  (->> (s/split text #"\n\n")
       (map parse-line)
       (into [])))

(defn throw-item-to-other-monkeys [monkeys item monkey-num relief denominator]
  (let [monkey (get monkeys monkey-num)
        worry-lvl ((:operation monkey) item)
        worry-lvl (quot worry-lvl relief)
        worry-lvl (rem worry-lvl denominator)
        trow-to ((:test monkey) worry-lvl)]
    (update-in monkeys [trow-to :items] conj worry-lvl)))

(defn throw-all-item-to-other-monkeys [monkeys items monkey-num relief denominator]
  (->> items
       (reduce #(throw-item-to-other-monkeys %1 %2 monkey-num relief denominator) monkeys)))

(defn do-monkey-turn [monkeys monkey-num relief denominator]
  (let [items (get-in monkeys [monkey-num :items])]
    (-> monkeys
        (throw-all-item-to-other-monkeys items monkey-num relief denominator)
        (update-in [monkey-num :items] (constantly []))
        (update-in [monkey-num :inspected] + (count items)))))

(defn do-turn [monkeys _curr_turn relief denominator]
  (->> (count monkeys)
       (range)
       (reduce #(do-monkey-turn %1 %2 relief denominator) monkeys)))

(defn do-turns [text turns relief]
  (let [monkeys (parse-input text)
        denominator (->> monkeys (map :divisible-for) (reduce *))]
    (->> (range turns)
         (reduce #(do-turn %1 %2 relief denominator) monkeys)
         (map :inspected)
         (sort >)
         (take 2)
         (apply *))))

(defn part1 [text] (do-turns text 20 3))

(t/set-test part1
            (t/is (= 10605 (part1 (c/get-input "example.txt"))))
            (t/is (= 55458 (part1 (c/get-input "input.txt")))))
(defn part2 [text] (do-turns text 10000 1))

(t/set-test part2
            (t/is (= 2713310158 (part2 (c/get-input "example.txt"))))
            (t/is (= 14508081294 (part2 (c/get-input "input.txt")))))

