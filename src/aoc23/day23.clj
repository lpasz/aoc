(ns aoc23.day23
  "A Long Walk"
  (:require [clojure.test :as t]
            [core :as c]))

(def icy-valid-moves #{[:up \^] [:up \.]
                       [:down \v] [:down \.]
                       [:-> \>] [:-> \.]
                       [:<- \<] [:<- \.]})

(def valid-moves identity)

(defn next-coords [[coord visited] mtx rule]
  (let [visited (conj visited coord)]
    (->> (c/directions coord)
         (keep (fn [[dir coord]] (when (rule [dir (get mtx coord)]) coord)))
         (filter mtx)
         (c/reject visited)
         (map (fn [coord] [coord visited])))))

(defn next-paths [curr ends-at mtx rule]
  (let [coords (next-coords curr mtx rule)]
    (if (and (c/one? (count coords))
             (not (ends-at (ffirst coords))))
      (recur (first coords) ends-at mtx rule)
      coords)))

(defn parse [inp]
  (->> (c/to-matrix inp)
       (c/filter-by-value #(not (#{\#} %)))
       (into {})))

(defn longest-path [mtx ends-at curr-coord rule]
  (loop [paths  (c/queue [[curr-coord #{}]])
         cnt 0]
    (if (empty? paths)
      cnt
      (let [[curr-coord visited :as curr] (.peek paths)
            rest-paths (pop paths)]
        (if (ends-at curr-coord)
          (recur rest-paths  (max cnt (count visited)))
          (recur (->> (next-paths curr ends-at mtx rule)
                      (reduce conj rest-paths)) cnt))))))

(defn nodes [inp]
  (let [mtx (->> (c/to-matrix inp)
                 (c/filter-by-value #(not (#{\#} %)))
                 (into (sorted-map)))]
    (->> mtx
         (keys)
         (filter #(< 2 (count (next-coords [% #{%}] mtx identity)))))))

(defn distance-between-nodes [nodes start-at end-at mtx rule]
  (let [reach (conj (set nodes) start-at end-at)
        start-end (->> [start-at end-at]
                       (mapcat (fn [n] [n (->> (next-paths [n #{n}] reach mtx rule)
                                               (map (fn [[key values]] [key (count values)]))
                                               (into {}))])))
        nodes (->> nodes
                   (mapcat (fn [n]
                             [n (->> (next-paths [n #{n}] reach mtx rule)
                                     (mapcat (fn [nxt] (next-paths nxt reach mtx rule)))
                                     (map (fn [[key values]] [key (count values)]))
                                     (into {}))])))]
    (->> (concat start-end nodes)
         (partition 2)
         (map vec)
         (into {}))))

(defn longest-path-nodes [graph start-at ends-at]
  (loop [currs #{[start-at 0 #{start-at}]}
         max-cost 0]
    (if (empty? currs)
      max-cost
      (let [[curr-coord cost visited] (first currs)
            rcurrs (disj currs [curr-coord cost visited])
            visited (conj visited curr-coord)]
        (if (= ends-at curr-coord)
          (recur rcurrs (max max-cost cost))
          (recur (->> (get graph curr-coord [])
                      (c/reject (fn [[key _]] (visited key)))
                      (reduce (fn [acc [ncoord ncost]]
                                (conj acc [ncoord (+ ncost cost) visited])) rcurrs))
                 max-cost))))))

(defn part1 [input start-at ends-at]
  (-> (parse input)
      (longest-path #{ends-at} start-at icy-valid-moves)))

(t/set-test part1
            (t/is (= 94 (part1 (c/get-input "example.txt") [1 0] [21 22])))
            (t/is (= 2394 (part1 (c/get-input "input.txt") [1 0] [139 140]))))

(defn part2 [input start-at ends-at]
  (-> (nodes input)
      (distance-between-nodes start-at ends-at (parse input) valid-moves)
      (longest-path-nodes start-at ends-at)))

(t/set-test part2
            (t/is (= 154 (part2 (c/get-input "example.txt") [1 0] [21 22])))
            (t/is (= 6554 (part2 (c/get-input "input.txt") [1 0] [139 140]))))

