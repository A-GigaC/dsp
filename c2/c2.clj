(def primes
  (letfn [(sieve [s]
            (lazy-seq (cons (first s)
                            (sieve (remove #(zero? (mod % (first s))) 
                                           (rest s))))))]
    (sieve (iterate inc 2))))

(defn prime? [n]
  (every? #(not= 0 (mod n %)) 
          (take-while #(<= (* % %) n) primes)))
