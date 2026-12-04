(ns aoc22.day10
  (:require [clojure.test :as t]
            [core :as c]
            [clojure.string :as s]))

(defn to-instruction [line]
  (if (= "noop" line)
    [:noop]
    [:noop
     (->> (s/split line #" ")
          (last)
          (Integer/parseInt))]))

(defn parse-input [text]
  (->> (s/split-lines text)
       (mapcat to-instruction)
       (reductions (fn [[cycle reg] instruction]
                     (if (= :noop instruction)
                       [(inc cycle) reg]
                       [(inc cycle) (+ instruction reg)]))
                   [1 1])
       (into (sorted-map))))

(def cycles [20 60 100 140 180 220])

(defn part1 [text]
  (let [ci (parse-input text)]
    (reduce #(+ %1 (* %2 (ci %2))) 0 cycles)))

(t/set-test part1
            (t/is (= 13440 (part1 (c/get-input "input.txt")))))

(defn bit-on? [cycle reg]
  (#{reg (+ 1 reg) (+ 2 reg)} (rem cycle 40)))

(defn p [text]
  (print text)
  text)

(defn part2 [text]
  (->> (parse-input text)
       (map (fn [[cycle reg]] (if (bit-on? cycle reg) \# \space)))
       (partition 40)
       (map #(apply str %))
       (s/join "\n")
       (p)))

(t/set-test part2
            (t/is (= (str "###  ###  ####  ##  ###   ##  ####  ##  \n"
                          "#  # #  #    # #  # #  # #  #    # #  # \n"
                          "#  # ###    #  #    #  # #  #   #  #  # \n"
                          "###  #  #  #   # ## ###  ####  #   #### \n"
                          "#    #  # #    #  # # #  #  # #    #  # \n"
                          "#    ###  ####  ### #  # #  # #### #  # ")
                     (part2 (c/get-input "input.txt")))))

