sh bin/mqadmin updatetopic -n localhost:9876 -t BasicTestTopic -c DefaultCluster


$ docker exec -it rmqbroker bash
$ sh mqadmin updatetopic -t BasicTestTopic -c DefaultCluster