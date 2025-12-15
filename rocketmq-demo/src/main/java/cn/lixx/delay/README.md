sh bin/mqadmin updatetopic -n localhost:9876 -t DelayTestTopic -c DefaultCluster -a message.type=DELAY

$ docker exec -it rmqbroker bash
$ sh mqadmin updatetopic -t DelayTestTopic -c DefaultCluster -a +message.type=DELAY

sh mqadmin topicRoute -t DelayTestTopic

sh mqadmin deleteTopic -c DefaultCluster -t DelayTestTopic

> https://rocketmq.apache.org/zh/docs/featureBehavior/02delaymessage