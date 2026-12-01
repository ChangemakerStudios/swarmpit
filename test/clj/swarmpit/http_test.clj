(ns swarmpit.http-test
  (:require [clojure.test :refer :all]
            [swarmpit.http :refer :all])
  (:import (clojure.lang ExceptionInfo)))

(deftest execute-in-scope-test

  (testing "scope"
    (is (thrown-with-msg?
          ExceptionInfo #"HTTP failure"
          (execute-in-scope {:method :GET
                             :url    "invalid url"})))
    (is (thrown-with-msg?
          ExceptionInfo #"Some scope failure"
          (execute-in-scope {:method :GET
                             :url    "invalid url"
                             :scope  "Some scope"})))))

(deftest redact-url-test
  (let [redact #'swarmpit.http/redact-url]
    (testing "masks credentials in a url"
      (is (= "http://***@db:5984/swarmpit" (redact "http://admin:s3cret@db:5984/swarmpit"))))
    (testing "leaves a plain url alone"
      (is (= "http://db:5984/swarmpit" (redact "http://db:5984/swarmpit"))))
    (testing "an @ in the path is not mistaken for credentials"
      (is (= "http://db:5984/swarmpit/a@b" (redact "http://db:5984/swarmpit/a@b"))))
    (testing "nil stays nil"
      (is (nil? (redact nil))))))
