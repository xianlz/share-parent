package com.share.mq.rabbit.service;


import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.share.common.core.exception.ServiceException;
import com.share.mq.model.MessageModel;
import com.share.mq.model.MqSendModel;
import com.share.mq.rabbit.constants.MqConstants;
import com.share.mq.rabbit.dto.RabbitCorrelationData;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.TimeUnit;

@Component
@ConditionalOnBean(name = "rabbitTemplate")
@AllArgsConstructor
@Slf4j
public class RabbitMqService implements MqSendModel {

    private final RabbitTemplate rabbitTemplate;
    private final RedisTemplate redisTemplate;
    private final RabbitAdmin rabbitAdmin;



    @Override
    public boolean sendMessage(MessageModel messageModel, Integer delaySeconds) {
        if (!(messageModel instanceof RabbitCorrelationData)) {
            throw new IllegalArgumentException("RabbitMQ发送失败，期望参数类型为：RabbitCorrelationData ， 实际参数类型为：" + messageModel.getClass());
        }
        RabbitCorrelationData rabbitCorrelationData = (RabbitCorrelationData) messageModel;
        rabbitCorrelationData.setDelay(delaySeconds != null);
        rabbitCorrelationData.setDelayTime(delaySeconds);
        //redis 存储消息元数据
        int time = delaySeconds == null ? 0 : delaySeconds;
        redisTemplate.opsForValue().set(rabbitCorrelationData.getId(), JSON.toJSONString(rabbitCorrelationData), 10 + ((time / 60) > 0 ? time / 60 : 1), TimeUnit.MINUTES);
        //发送MQ消息
        sendMessage(rabbitCorrelationData, delaySeconds);
        return true;
    }

    private void sendMessage(RabbitCorrelationData rabbitCorrelationData, Integer delaySeconds) {
        byte[] messageBody = null;
        if (rabbitCorrelationData.getMessage() instanceof String) {
            messageBody = JSON.toJSONString(rabbitCorrelationData.getMessage()).getBytes(StandardCharsets.UTF_8);
        } else {
            messageBody = JSON.toJSONString(rabbitCorrelationData).getBytes(StandardCharsets.UTF_8);
        }
        // .withBody(messageBody) 部分是 真正传递到消费者的
        // send参数中的rabbitCorrelationData只会在回调中使用，不会到消费者
        Message message = MessageBuilder
                .withBody(messageBody).setContentType(MessageProperties.CONTENT_TYPE_TEXT_PLAIN)
                .setHeader("correlation_id", rabbitCorrelationData.getId())
                .setHeader("retry_count", rabbitCorrelationData.getRetryCount())
                .setHeader("is_delay", rabbitCorrelationData.isDelay())
                .build();
        if (delaySeconds != null) {
            message.getMessageProperties()
                    .setDelay(delaySeconds * 1000);
        }
        exchangeAndQueue(rabbitCorrelationData, delaySeconds != null);
        rabbitTemplate.send(rabbitCorrelationData.getExchangeName(), rabbitCorrelationData.getRoutingKey(), message, rabbitCorrelationData);
    }

    private void exchangeAndQueue(RabbitCorrelationData rabbitCorrelationData, boolean isDelay) {
        Exchange exchange = null;
        // 1. 处理交换机
        //交换机是否存在
        boolean exchangeExists = isExchangeExists(rabbitCorrelationData.getExchangeName());
        if (!exchangeExists) {
            //是否创建队列
            exchange = createExchange(rabbitCorrelationData.getExchangeName(), rabbitCorrelationData.getExchangeType(), isDelay);
            rabbitAdmin.declareExchange(exchange);
            log.info("完成创建交换机：{} 类型 ：{}", exchange.getName(), exchange.getType());
        }
        // 2. 处理队列
        String queueName = generateQueueName(rabbitCorrelationData.getExchangeName(), rabbitCorrelationData.getRoutingKey());
        boolean queueExists = isQueueExists(queueName);
        Queue queue = null;
        if (!queueExists) {
            queue = new Queue(queueName, true, false, false);
            rabbitAdmin.declareQueue(queue);
            log.info("完成创建队列：{}", queue.getName());
        }
        Binding binding = null;

        // 3. 确保绑定存在（直接声明，利用异常处理）
        ensureBindingExists(rabbitCorrelationData.getExchangeName(), queueName, rabbitCorrelationData.getRoutingKey());

    }

    private void ensureBindingExists(String exchangeName, String queueName, String routingKey) {
        try {
            Binding binding = new Binding(queueName, Binding.DestinationType.QUEUE, exchangeName, routingKey, null);
            rabbitAdmin.declareBinding(binding);
            log.info("绑定已就绪: {}->{}[{}]", exchangeName, queueName, routingKey);
        } catch (Exception e) {
            // 绑定已存在的异常可以安全忽略
            if (e.getMessage().contains("already exists") ||
                    (e.getCause() != null && e.getCause().getMessage().contains("no exchange"))) {
                log.debug("绑定已存在: {}->{}[{}]", exchangeName, queueName, routingKey);
            } else {
                log.warn("绑定声明异常（可能已存在）: {}->{}[{}]", exchangeName, queueName, routingKey, e);
            }
        }
    }


    private Exchange createExchange(String exchangeName, MqConstants.ExchangeType exchangeType, Boolean isDelay) {
        if (isDelay) {
            Map<String, Object> args = new HashMap<>();
            args.put("x-delayed-type", exchangeType.getName()); // 指定交换机类型（如 direct、topic 等）
            return new CustomExchange(exchangeName, "x-delayed-message", true, false, args);
        }
        switch (exchangeType) {
            case FANOUT_EXCHANGE:
                return new FanoutExchange(exchangeName, true, false);
            case DIRECT_EXCHANGE:
                return new DirectExchange(exchangeName, true, false);
            case TOPIC_EXCHANGE:
                return new TopicExchange(exchangeName, true, false);
            case HEADERS_EXCHANGE:
//                return new HeadersExchange();
                throw new ServiceException("暂不支持该类型：" + MqConstants.ExchangeType.HEADERS_EXCHANGE.getName() + "交换机创建！");
            default:
                throw new ServiceException("暂不支持该类型：" + MqConstants.ExchangeType.HEADERS_EXCHANGE.getName() + "交换机创建！");
        }

    }

    public String generateQueueName(String exchangeName, String routingKey) {
        return exchangeName + StringPool.DOT + routingKey + StringPool.DOT + "queue";
    }

    private boolean isQueueExists(String queueName) {
        Properties queueProperties = rabbitAdmin.getQueueProperties(queueName);
        return queueProperties != null;
    }

    private boolean isExchangeExists(String exchangeName) {
        try {
            // 关键：通过 RabbitTemplate.execute() 获取 Spring 管理的 Channel
            // 被动声明交换机：仅查询，不创建
            // 无异常 → 交换机存在
            // 捕获 Channel 操作中的异常（如 404）
            // 交换机不存在
            // 其他异常向上抛出（被外层 try-catch 捕获）
            return Boolean.TRUE.equals(rabbitTemplate.execute(channel -> {
                try {
                    // 被动声明交换机：仅查询，不创建
                    channel.exchangeDeclarePassive(exchangeName);
                    // 无异常 → 交换机存在
                    return true;
                } catch (IOException e) {
                    // 捕获 Channel 操作中的异常（如 404）
                    if (e.getCause().getMessage().contains("404")) {
                        return false; // 交换机不存在
                    }
                    // 其他异常向上抛出（被外层 try-catch 捕获）
                    throw e;
                }
            }));
        } catch (Exception e) {
            // 处理整体异常（如连接超时、权限不足）
            if (e.getCause() instanceof IOException && e.getCause().getMessage().contains("404")) {
                return false;
            }
            throw new AmqpException("查询交换机失败：" + e.getMessage(), e);
        }
    }

}
