(defn notify-storage [storage resource quantity]
  (send storage 
        (fn [state]
          (swap! (:atom state) update resource + quantity)
          (doseq [processor (:processors state)]
            (send processor :check-resources))
          state)))

