(ns swarmpit.couchdb.auth-test
  (:require [clojure.test :refer :all]
            [swarmpit.couchdb.client :as cc]))

(defn- sent-options
  "Options the couch client hands to the http layer for one request."
  [config secrets]
  (let [sent (atom nil)]
    (with-redefs [swarmpit.config/config config
                  swarmpit.docker.secret/get secrets
                  swarmpit.http/execute-in-scope (fn [req] (reset! sent req) {:body {}})]
      (cc/version))
    (:options @sent)))

(deftest couch-auth-test
  (testing "no user configured sends no credentials (couchdb 2.x admin party)"
    (is (nil? (:basic-auth (sent-options {:db-url "http://db:5984"} (constantly nil))))))

  (testing "user and password from env"
    (is (= ["admin" "s3cret"]
           (:basic-auth (sent-options {:db-url      "http://db:5984"
                                       :db-user     "admin"
                                       :db-password "s3cret"}
                                      (constantly nil))))))

  (testing "password from a docker secret"
    (is (= ["admin" "from-secret"]
           (:basic-auth (sent-options {:db-url             "http://db:5984"
                                       :db-user            "admin"
                                       :db-password-secret "couchdb_password"}
                                      {"couchdb_password" "from-secret"})))))

  (testing "env password wins over the secret"
    (is (= ["admin" "s3cret"]
           (:basic-auth (sent-options {:db-url             "http://db:5984"
                                       :db-user            "admin"
                                       :db-password        "s3cret"
                                       :db-password-secret "couchdb_password"}
                                      {"couchdb_password" "from-secret"})))))

  (testing "the url stays free of credentials"
    (let [sent (atom nil)]
      (with-redefs [swarmpit.config/config {:db-url "http://db:5984" :db-user "admin" :db-password "s3cret"}
                    swarmpit.http/execute-in-scope (fn [req] (reset! sent req) {:body {}})]
        (cc/version))
      (is (= "http://db:5984/" (:url @sent))))))
