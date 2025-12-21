(defn philosopher [id forks think-time eat-time]
  (let [left (ref 0)
        right (ref 0)
        left-fork (nth forks (mod id (count forks)))
        right-fork (nth forks (mod (inc id) (count forks)))]
    (future
      (dotimes [_ 10]
        (Thread/sleep think-time)
        (dosync
         (alter left-fork update :count inc)
         (alter right-fork update :count inc)
         (Thread/sleep eat-time))))))

(defn -main [n]
  (let [forks (repeatedly n #(ref {:count 0}))
        philosophers (map #(philosopher % forks 100 50) (range n))]
    (doseq [p philosophers] @p)))

