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
    (testing "a password with an unencoded slash is still masked"
      (is (= "http://***@db" (redact "http://127.0.0.1:1/secret@db")))
      (is (= "http://***@db:5984/swarmpit" (redact "http://admin:pa/ss@db:5984/swarmpit"))))
    (testing "user without password is masked"
      (is (= "http://***@db:5984" (redact "http://admin@db:5984"))))
    (testing "an @ in the path after a plain host is left alone"
      (is (= "http://localhost/v1.44/distribution/repo:tag@sha256:abc/json"
             (redact "http://localhost/v1.44/distribution/repo:tag@sha256:abc/json")))
      (is (= "http://db/swarmpit/a@b" (redact "http://db/swarmpit/a@b"))))
    (testing "an @ in the query string is left alone"
      (is (= "http://influx:8086/query?q=a@b" (redact "http://influx:8086/query?q=a@b"))))
    (testing "an @ in a host:port path is masked, erring on the safe side"
      (is (= "http://***@b" (redact "http://db:5984/swarmpit/a@b"))))
    (testing "nil stays nil"
      (is (nil? (redact nil))))))
