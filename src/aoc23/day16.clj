(ns aoc23.day16
  "The Floor Will Be Lava"
  (:require [clojure.test :as t]
            [core :as c]
            [clojure.string :as str]))

(def start-coords-and-dir [[-1 0] "➡️"])

(defn- next-coord-by-dir [[[x y] dir]]
  (case dir
    "⬆"  [x (dec y)]
    "⬇️"  [x (inc y)]
    "➡️"  [(inc x) y]
    "⬅️"  [(dec x) y]))

(defn- next-coord-and-dir [mtx [coord dir]]
  (let [next-coord (next-coord-by-dir [coord dir])]
    (when-let [itm (get mtx next-coord)]
      (case [itm dir]
        [\| "➡️"] [[next-coord "⬆"] [next-coord "⬇️"]]
        [\| "⬅️"] [[next-coord "⬆"] [next-coord "⬇️"]]
        [\- "⬆"] [[next-coord "⬅️"] [next-coord "➡️"]]
        [\- "⬇️"] [[next-coord "⬅️"] [next-coord "➡️"]]
        [\\ "⬆"] [[next-coord "⬅️"]]
        [\\ "⬇️"] [[next-coord "➡️"]]
        [\\ "⬅️"] [[next-coord "⬆"]]
        [\\ "➡️"] [[next-coord "⬇️"]]
        [\/ "⬆"] [[next-coord "➡️"]]
        [\/ "⬇️"] [[next-coord "⬅️"]]
        [\/ "⬅️"] [[next-coord "⬇️"]]
        [\/ "➡️"] [[next-coord "⬆"]]
        [[next-coord dir]]))))

(defn- new-next-coords [mtx beam energized]
  (->> (next-coord-and-dir mtx beam)
       (c/reject energized)))

(defn- move [start-coords-and-dir mtx]
  (loop [beams [start-coords-and-dir]
         energized-coords #{}
         energized-coords-and-dir #{}]
    (if (empty? beams)
      energized-coords
      (let [beam (first beams)
            nexts (new-next-coords mtx beam energized-coords-and-dir)
            energized-coords-and-dir (conj energized-coords-and-dir beam)
            energized-coords (conj energized-coords (first beam))
            beams (reduce conj (rest beams) nexts)]
        (recur beams energized-coords energized-coords-and-dir)))))

(defn- generate-borders-up-down [n]
  (for [x (range n)]
    (for [[y dir] [[-1 "⬇️"] [n "⬆"]]]
      [[x y] dir])))

(defn- generate-borders-left-right [n]
  (for [x (range n)]
    (for [[y dir] [[-1 "➡️"] [n "⬅️"]]]
      [[y x] dir])))

(defn- edges [inp]
  (let [n (count (str/split-lines inp))]
    (c/flatten-once (concat (generate-borders-up-down n)
                            (generate-borders-left-right n)))))

(defn part1
  ([input] (part1 input start-coords-and-dir))
  ([input coords-and-dir]
   (->> (c/to-matrix input)
        (move coords-and-dir)
        (count)
        (dec))))

(t/set-test part1
            (t/is (= 46 (part1 (c/get-input "example.txt"))))
            (t/is (= 7034 (part1 (c/get-input "input.txt")))))

(defn part2 [inp]
  (->> (edges inp)
       (map #(part1 inp %))
       (reduce max)))

(t/set-test part2
            (t/is (= 51 (part2 (c/get-input "example.txt"))))
            (t/is (= 7759 (part2 (c/get-input "input.txt")))))

