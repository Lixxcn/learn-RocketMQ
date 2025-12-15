package cn.lixx.basic;

import java.nio.charset.StandardCharsets;
import java.util.Collections;

import org.apache.rocketmq.client.apis.ClientConfiguration;
import org.apache.rocketmq.client.apis.ClientServiceProvider;
import org.apache.rocketmq.client.apis.consumer.ConsumeResult;
import org.apache.rocketmq.client.apis.consumer.FilterExpression;
import org.apache.rocketmq.client.apis.consumer.PushConsumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BasicConsumer {
    private static final Logger logger = LoggerFactory.getLogger(BasicConsumer.class);

    public static void main(String[] args) throws Exception {
        // 1. 获取服务提供者
        final ClientServiceProvider provider = ClientServiceProvider.loadService();

        // 2. 配置接入点 (注意：RocketMQ 5.0 这里填 Proxy 端口 8081，不是 9876)
        String endpoints = "localhost:8081";
        ClientConfiguration clientConfiguration = ClientConfiguration.newBuilder()
                .setEndpoints(endpoints)
                .build();

        // 3. 构建消费者
        String consumerGroup = "BasicGroup"; // 消费者组名
        String topic = "BasicTestTopic"; // 要订阅的 Topic

        PushConsumer pushConsumer = provider.newPushConsumerBuilder()
                .setClientConfiguration(clientConfiguration)
                .setConsumerGroup(consumerGroup)
                // 订阅所有 Tag (FilterExpression.SUB_ALL)
                .setSubscriptionExpressions(Collections.singletonMap(topic, FilterExpression.SUB_ALL))
                // 【核心逻辑】这里监听消息
                .setMessageListener(messageView -> {
                    // 把收到的字节数组转成字符串
                    String msg = StandardCharsets.UTF_8.decode(messageView.getBody()).toString();
                    logger.info("消费者收到消息: {}", msg);
                    logger.info("消息ID: {}", messageView.getMessageId());

                    // 返回成功，表示“我吃完了，你可以删了”
                    return ConsumeResult.SUCCESS;
                })
                .build();

        logger.info("消费者已启动，正在等待消息...");

        // 4. 【关键】让主线程不退出，一直挂着等待消息
        Thread.sleep(Long.MAX_VALUE);

        // 如果你需要关闭，调用 pushConsumer.close();
    }
}
