(defn generate-strings [alphabet n]
  (letfn [(add-char [strings]
            (mapcat (fn [s]
                      (map #(str s %) 
                           (remove #(= (last s) %) alphabet)))
                    strings))]
    (if (<= n 0)
      [""]
      (reduce (fn [acc _] (add-char acc)) 
              alphabet 
              (range 1 n)))))