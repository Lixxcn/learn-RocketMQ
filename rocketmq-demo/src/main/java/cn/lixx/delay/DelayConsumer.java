package cn.lixx.delay;

import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.util.Collections;

import org.apache.rocketmq.client.apis.ClientConfiguration;
import org.apache.rocketmq.client.apis.ClientServiceProvider;
import org.apache.rocketmq.client.apis.consumer.ConsumeResult;
import org.apache.rocketmq.client.apis.consumer.FilterExpression;
import org.apache.rocketmq.client.apis.consumer.PushConsumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DelayConsumer {
    private static final Logger logger = LoggerFactory.getLogger(DelayConsumer.class);

    public static void main(String[] args) throws Exception {
        final ClientServiceProvider provider = ClientServiceProvider.loadService();

        // 1. 依然连接 Proxy 端口
        String endpoints = "localhost:8081";
        ClientConfiguration clientConfiguration = ClientConfiguration.newBuilder()
                .setEndpoints(endpoints)
                .build();

        // 2. 订阅 Topic
        String consumerGroup = "DelayGroup";
        String topic = "DelayTestTopic"; // 更换新的 Topic 即可

        PushConsumer pushConsumer = provider.newPushConsumerBuilder()
                .setClientConfiguration(clientConfiguration)
                .setConsumerGroup(consumerGroup)
                .setSubscriptionExpressions(Collections.singletonMap(topic, FilterExpression.SUB_ALL))
                .setMessageListener(messageView -> {
                    String msg = StandardCharsets.UTF_8.decode(messageView.getBody()).toString();

                    // 【观察重点】打印当前时间，看是不是真的晚了 10 秒
                    logger.info("[{}] 收到消息: {}", LocalTime.now(), msg);

                    return ConsumeResult.SUCCESS;
                })
                .build();

        logger.info("延时消费者已启动...等待那个 10 秒后的快递...");
        Thread.sleep(Long.MAX_VALUE);
    }
}