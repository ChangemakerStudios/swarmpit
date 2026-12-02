(ns swarmpit.config
  (:require [environ.core :refer [env]]))

(def default
  (atom {:docker-sock         "/var/run/docker.sock"
         :docker-api          "1.44"
         :docker-http-timeout 15000
         :log-level           "info"
         :db-url              "http://localhost:5984"
         :influxdb-url        nil
         :agent-url           nil
         :agent-token         nil
         :work-dir            "/tmp"
         :instance-name       nil
         :api-token-expiry-days nil
         :event-token         nil
         :maintenance-image   "docker:cli"
         :password-hashing    {:alg        :pbkdf2+sha512
                               :iterations 200000}}))

(def environment
  (->> {:docker-sock         (env :swarmpit-docker-sock)
        :docker-api          (env :swarmpit-docker-api)
        :docker-http-timeout (env :swarmpit-docker-http-timeout)
        :log-level           (env :swarmpit-log-level)
        :db-url              (env :swarmpit-db)
        :db-user             (env :swarmpit-db-user)
        :db-password         (env :swarmpit-db-password)
        :db-password-secret  (env :swarmpit-db-password-secret)
        :influxdb-url        (env :swarmpit-influxdb)
        :agent-url           (env :swarmpit-agent-url)
        :agent-token         (env :swarmpit-agent-token)
        :work-dir            (env :swarmpit-workdir)
        :instance-name       (env :swarmpit-instance-name)
        :api-token-expiry-days (env :swarmpit-api-token-expiry-days)
        :event-token         (env :swarmpit-event-token)
        :maintenance-image   (env :swarmpit-maintenance-image)}
       (into {} (remove #(nil? (val %))))))

(def ^:private dynamic (atom {}))

(defn update!
  [config] (reset! dynamic config))

(defn config
  ([] (->> [@default environment @dynamic]
           (apply merge)))
  ([key] ((config) key)))
