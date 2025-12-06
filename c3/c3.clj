(defn parallel-filter [pred coll chunk-size]
  (if (empty? coll)
    '()
    (let [chunks (partition-all chunk-size coll)
          futures (doall (map #(future (doall (filter pred %))) 
                              chunks))]
      (lazy-seq (mapcat deref futures)))))

(defn -main []
  (time (doall (parallel-filter even? (range 10000) 1000))))
