(ns swarmpit.docker.engine.mapper.inbound-test
  (:require [clojure.test :refer :all]
            [swarmpit.docker.engine.mapper.inbound :refer [->node-host]]))

(def ^:private info
  {:OperatingSystem    "Ubuntu 24.04.4 LTS"
   :OSVersion          "24.04"
   :KernelVersion      "6.8.0-85-generic"
   :Containers         16
   :ContainersRunning  12
   :ContainersPaused   1
   :ContainersStopped  3
   :Images             40
   :Driver             "overlay2"
   :DockerRootDir      "/var/lib/docker"
   :CgroupDriver       "systemd"
   :CgroupVersion      "2"
   :DefaultRuntime     "runc"
   :LoggingDriver      "json-file"
   :LiveRestoreEnabled false})

(deftest node-host-maps-engine-info
  (let [host (->node-host info 93784.21)]
    (is (= "Ubuntu 24.04.4 LTS" (:os host)))
    (is (= "6.8.0-85-generic" (:kernel host)))
    (is (= {:total 16 :running 12 :paused 1 :stopped 3} (:containers host)))
    (is (= 93784 (:uptime host)))))

(deftest node-host-uptime-unknown
  (is (nil? (:uptime (->node-host info nil))))
  (is (nil? (:uptime (->node-host info 0)))))

(deftest node-host-clock-offset
  (testing "a node clock a minute ahead, reported with a non-UTC offset as docker does"
    (let [ahead (-> (java.time.OffsetDateTime/now (java.time.ZoneOffset/ofHours -4))
                    (.plusSeconds 60)
                    (str))
          host (->node-host (assoc info :SystemTime ahead) nil)]
      (is (< 58 (:clockOffset host) 62))
      (is (= "-04:00" (:utcOffset host)))
      (is (re-matches #"\d{4}-\d{2}-\d{2} \d{2}:\d{2}" (:localTime host)))))
  (testing "local time is the node's own wall clock, not converted to UTC"
    (is (= "2026-10-19 14:32" (:localTime (->node-host (assoc info :SystemTime "2026-10-19T14:32:05.123456789-04:00") nil)))))
  (testing "UTC hosts report Z"
    (is (= "Z" (:utcOffset (->node-host (assoc info :SystemTime "2026-10-19T18:32:05Z") nil)))))
  (testing "missing or unparseable system time"
    (is (nil? (:clockOffset (->node-host info nil))))
    (is (nil? (:localTime (->node-host (assoc info :SystemTime "garbage") nil))))))
