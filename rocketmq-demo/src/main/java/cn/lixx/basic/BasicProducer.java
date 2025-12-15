package cn.lixx.basic;

import org.apache.rocketmq.client.apis.ClientConfiguration;
import org.apache.rocketmq.client.apis.ClientServiceProvider;
import org.apache.rocketmq.client.apis.message.Message;
import org.apache.rocketmq.client.apis.producer.Producer;
import org.apache.rocketmq.client.apis.producer.SendReceipt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BasicProducer {
    private static final Logger logger = LoggerFactory.getLogger(BasicProducer.class);

    public static void main(String[] args) throws Exception {
        // 1. 获取服务提供者
        final ClientServiceProvider provider = ClientServiceProvider.loadService();

        // 2. 配置接入点 (Proxy 端口 8081)
        String endpoints = "localhost:8081";
        ClientConfiguration clientConfiguration = ClientConfiguration.newBuilder()
                .setEndpoints(endpoints)
                .build();

        // 3. 构建生产者
        // 5.0 SDK 的 Producer 通常不需要绑定具体的 Topic，发送时指定即可
        Producer producer = provider.newProducerBuilder()
                .setClientConfiguration(clientConfiguration)
                .build();

        String topic = "BasicTestTopic";

        // 4. 发送 3 条消息测试
        for (int i = 1; i <= 3; i++) {
            String text = "Hello RocketMQ - " + i;

            // 构建消息
            Message message = provider.newMessageBuilder()
                    .setTopic(topic)
                    .setTag("TagA") // 给消息打个标签
                    .setKeys("Key_" + i) // 给消息设个唯一Key（方便以后查）
                    .setBody(text.getBytes())
                    .build();

            // 发送！
            try {
                SendReceipt sendReceipt = producer.send(message);
                logger.info("发送成功！消息ID: {}", sendReceipt.getMessageId());
            } catch (Exception e) {
                logger.error("发送失败", e);
            }
        }

        // 5. 关闭资源
        producer.close();
        // 生产者发完就退出了，不需要 Thread.sleep
    }
}
