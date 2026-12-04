(ns aoc23.day10
  "Pipe Maze"
  (:require [clojure.test :as t]
            [core :as c]))

(defn- find-start [mtx]
  (->> mtx
       (filter #(= \S (val %)))
       (ffirst)))

(defn- next-directions [[x y]]
  {:north [x (dec y)] :west [(dec x) y] :east [(inc x) y] :south [x (inc y)]})

(def pipe-directions {\| {:south :south :north :north} ;; is a vertical pipe connecting north and south.
                      \- {:east :east :west :west} ;; is a horizontal pipe connecting east and west.
                      \L {:south :east :west :north} ;; is a 90-degree bend connecting north and east.
                      \J {:south :west :east :north} ;; is a 90-degree bend connecting north and west.
                      \7 {:north :west :east :south} ;; is a 90-degree bend connecting south and west.
                      \F {:north :east :west :south} ;; is a 90-degree bend connecting south and east.
                      })

(defn- walk-one-step [mtx [direction position]]
  (let [current-pipe (get mtx position)
        next-direction (get-in pipe-directions [current-pipe direction])
        next-position (get (next-directions position) next-direction)]
    (when (and current-pipe
               next-direction
               next-position)
      [next-direction next-position])))

(defn- find-next-valid-step
  "try to find a valid next step, and it's direction"
  [mtx position]
  (->> (next-directions position)
       (filter #(walk-one-step mtx %))
       (first)))

(defn- find-pipe-loop
  "get all position that form the pipe loop"
  [mtx start-position]
  (loop [curr-dir-pos (find-next-valid-step mtx start-position)
         positions [start-position]]
    (let [[_direction position] curr-dir-pos]
      (if (= start-position position)
        positions
        (recur (walk-one-step mtx curr-dir-pos)
               (conj positions position))))))

(defn part1 [inp]
  (let [mtx (c/to-matrix inp)
        pipe-loop-points (find-pipe-loop mtx (find-start mtx))]
    (quot (count pipe-loop-points) 2)))

(t/set-test part1
            (t/is (= 4 (part1 (c/get-input "example.txt"))))
            (t/is (= 8 (part1 (c/get-input "example2.txt"))))
            (t/is (= 7005 (part1 (c/get-input "input.txt")))))

(defn part2 [inp]
  (let [mtx (c/to-matrix inp)
        pipe-loop-points (find-pipe-loop mtx (find-start mtx))
        pipe-loop-area (c/shoelaces-formula-area pipe-loop-points)
        points-inside-loop (c/pick-theorem-internal-points pipe-loop-area (count pipe-loop-points))]
    points-inside-loop))

(t/set-test part2
            (t/is (= 1 (part2 (c/get-input "example.txt"))))
            (t/is (= 1 (part2 (c/get-input "example2.txt"))))
            (t/is (= 4 (part2 (c/get-input "example3.txt"))))
            (t/is (= 8 (part2 (c/get-input "example4.txt"))))
            (t/is (= 417 (part2 (c/get-input "input.txt")))))

(comment
  (assert (= 4 (part1 example)))
  (assert (= 8 (part1 example2)))
  (assert (= 7005 (part1 input)))
  (assert (c/one? (part2 example)))
  (assert (c/one? (part2 example2)))
  (assert (= 4 (part2 example3)))
  (assert (= 8 (part2 example4)))
  (assert (= 417 (part2 input)))
  ;;
  )
