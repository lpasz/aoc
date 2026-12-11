(ns aoc26.day10
  (:require [core :as c]
            [clojure.test :as t]
            [clojure.string :as s]))

(defn parse [file-path]
  (let [mtxs (-> (c/get-input file-path)
                 (s/split #"\n\n"))]
    (->> mtxs
         (map s/split-lines)
         (map seq)
         (map c/transpose)
         (map  (fn [tmtx]
                 (->> tmtx
                      (partition-by (fn [line] (every? #(= \# %) line)))
                      (map c/transpose)
                      (c/reject (fn [mtx] (every? #(= [\#] %) mtx)))
                      (map c/to-matrix)
                      (map (fn [mtx] (c/filter-by-value #(not= \# %) mtx)))
                      (map #(into (sorted-map) %))))))))

(defn robot [m]
  (let [start (->> m (c/filter-by-value #(= \@ %)) (ffirst))
        shelter (->> m (c/filter-by-value #(= \S %)) (ffirst))
        graph (c/matrix-to-unweighted-graph m some?)]
    {:start start
     :shelter shelter
     :graph graph
     :steps-to-shelter (c/unweighted-graph-distances graph shelter)}))

(defn travel-alone [robots]
  (->> robots
       (map (fn [{:keys [start steps-to-shelter]}] (steps-to-shelter start)))
       (c/sum)))

(defn part1 [file-path]
  (->> file-path
       (parse)
       (map #(map robot %))
       (map travel-alone)
       (c/product)))

(t/set-test part1
            (t/is (= 48384 (part1 "example.txt")))
            (t/is (= 57388498944 (part1 "input.txt")))
            ;
            )

(defn can-move? [graph from to]
  (contains? (graph from) to))

(defn broadcast [graphs coords]
  (for [dir [:up :down :left :right]]
    (mapv
     (fn [graph coord]
       (let [target (c/move dir coord)]
         (if (can-move? graph coord target)
           target
           coord)))
     graphs
     coords)))

(defn steps-left [steps-to-shelter coords]
  (->> (map get steps-to-shelter coords)
       (apply max)))

(defn travel-together [robots]
  (let [start (mapv :start robots)
        finish (mapv :shelter robots)
        graphs (mapv :graph robots)
        steps-left (partial steps-left (mapv :steps-to-shelter robots))]
    (loop [open (sorted-set [(steps-left start) 0 start])
           best-steps {start 0}]
      (when-let [[_total steps coords :as entry] (first open)]
        (cond
          (= coords finish) steps
          (< (best-steps coords) steps) (recur (disj open entry) best-steps)
          :else
          (let [next-steps (inc steps)
                nexts (->> (broadcast graphs coords)
                           (distinct)
                           (filter #(< next-steps (best-steps % ##Inf))))]
            (recur (into (disj open entry)
                         (map #(vector (+ next-steps (steps-left %)) next-steps %))
                         nexts)
                   (into best-steps (map #(vector % next-steps)) nexts))))))))

(defn part2 [file-path]
  (->> file-path
       (parse)
       (map #(map robot %))
       (map travel-together)
       (c/product)))

(t/set-test part2
            (t/is (= 11424 (part2 "example.txt")))
            (t/is (= 1097652175 (part2 "input.txt")))
            ;;
            )
