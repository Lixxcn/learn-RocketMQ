package cn.lixx.delay;

import java.time.LocalTime;

import org.apache.rocketmq.client.apis.ClientConfiguration;
import org.apache.rocketmq.client.apis.ClientServiceProvider;
import org.apache.rocketmq.client.apis.message.Message;
import org.apache.rocketmq.client.apis.producer.Producer;
import org.apache.rocketmq.client.apis.producer.SendReceipt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DelayProducer {
    private static final Logger logger = LoggerFactory.getLogger(DelayProducer.class);

    public static void main(String[] args) throws Exception {
        final ClientServiceProvider provider = ClientServiceProvider.loadService();

        String endpoints = "localhost:8081";
        ClientConfiguration clientConfiguration = ClientConfiguration.newBuilder()
                .setEndpoints(endpoints)
                .build();

        Producer producer = provider.newProducerBuilder()
                .setClientConfiguration(clientConfiguration)
                .build();

        String topic = "DelayTestTopic";

        // 设定延时时间：10 秒
        long delayTime = 10 * 1000;
        // 计算目标投递时间戳 = 当前时间 + 10秒
        long deliverTimeStamp = System.currentTimeMillis() + delayTime;

        Message message = provider.newMessageBuilder()
                .setTopic(topic)
                .setBody("这是一条穿越时空的消息".getBytes())
                // 【核心代码】设置投递时间戳
                .setDeliveryTimestamp(deliverTimeStamp)
                .build();

        try {
            // 发送消息
            SendReceipt sendReceipt = producer.send(message);
            logger.info("[{}] 发送成功！设定投递时间戳: {}", LocalTime.now(), deliverTimeStamp);
            logger.info("请立刻切到消费者窗口，观察 10 秒后的反应...");
        } catch (Exception e) {
            logger.error("发送失败", e);
        }

        producer.close();
    }
}