(ns aoc24.day20
  (:require [clojure.test :as t]
            [core :as c]))

(defn possible-cheats
  ([k]
   (->> (c/cross k 2)
        (map (fn [[p1 _ p2]] [p1 2 p2]))))
  ([k ks]
   (->> ks
        (filter #(not= k %))
        (keep #(let [md (c/euclidean-distance  k %)]
                 (when (<= md 20)
                   [k md %]))))))

(defn valid-cheats [dist end possible-cheats]
  (->> possible-cheats
       (keep (fn [[c1 md c3]]
               (let [v1 (dist c1)
                     v3 (dist c3)]
                 (when (and (number? v1) (number? v3)
                            (> v3 v1))
                   (let [n (if (< (dist end) v3)
                             (- (dist end)
                                (+ (- v3 (dist end)) v1 md))
                             (- v3 v1 md))]
                     (when (pos? n) [#{c1 c3} n]))))))))

(defn apply-cheating [{:keys [end dist coords]} possible-cheats-fn]
  (->> coords
       (reduce (fn [acc k]
                 (->> (possible-cheats-fn k)
                      (valid-cheats dist end)
                      (reduce (fn [acc [k v]] (assoc acc k v)) acc)))
               {})
       (group-by second)
       (map (fn [[k v]] [k (count v)]))
       (filter #(>= (first %) 100))
       (map second)
       (c/sum)))

(defn parse-input [file]
  (let [mtx (c/to-matrix (c/get-input file))
        start (c/find-matrix-coord-of mtx \S)
        end (c/find-matrix-coord-of mtx \E)
        graph (c/cost-to-graph (c/matrix-to-graph mtx #{\S \E \.}))
        dist (c/unweighted-graph-distances graph start)
        coords (keys dist)]
    {:dist dist :coords coords :end end}))

(defn part1 [file]
  (apply-cheating (parse-input file) possible-cheats))

(t/set-test part1
            (t/is (= 1415 (part1 "input.txt"))))

(defn part2 [file]
  (let [input (parse-input file)
        possible-cheats-fn #(possible-cheats % (:coords input))]
    (apply-cheating input possible-cheats-fn)))

(t/set-test part2
            (t/is (= 1022577 (part2 "input.txt"))))








