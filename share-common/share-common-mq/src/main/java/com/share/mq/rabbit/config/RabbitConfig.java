package com.share.mq.rabbit.config;


import com.alibaba.fastjson2.JSON;
import com.share.mq.rabbit.dto.RabbitCorrelationData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.RedisTemplate;

import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.concurrent.TimeUnit;


@ConditionalOnBean(RabbitMqProperties.class)  // 使用类字面量
@AutoConfigureAfter(RabbitMqProperties.class)
@Configuration
@Slf4j
public class RabbitConfig {

    @Autowired
    private RabbitMqProperties rabbitMqProperties;
    @Autowired
    private RedisTemplate redisTemplate;

    @Bean
    public CachingConnectionFactory connectionFactory() {
        CachingConnectionFactory connectionFactory = new CachingConnectionFactory();
        connectionFactory.setHost(rabbitMqProperties.getHost());
        connectionFactory.setPort(rabbitMqProperties.getPort());
        connectionFactory.setUsername(rabbitMqProperties.getUsername());
        connectionFactory.setPassword(rabbitMqProperties.getPassword());
        connectionFactory.setVirtualHost(rabbitMqProperties.getVirtualHost());
        String publisherConfirmType = rabbitMqProperties.getPublisherConfirmType();
        connectionFactory.setPublisherConfirmType(CachingConnectionFactory.ConfirmType.valueOf(publisherConfirmType));
        connectionFactory.setConnectionTimeout(rabbitMqProperties.getConnectionTimeout());
        connectionFactory.setRequestedHeartBeat(rabbitMqProperties.getRequestedHeartbeat());
        connectionFactory.setPublisherReturns(rabbitMqProperties.getPublisherReturns());
        log.info("自定义RabbitMQ连接工厂已创建，连接至: {}:{}", rabbitMqProperties.getHost(), rabbitMqProperties.getPort());
        return connectionFactory;
    }

    @Bean
    public RabbitTemplate rabbitTemplate(CachingConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        // 设置消息转换器
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        // 开启返回模式
        rabbitTemplate.setMandatory(true);
        // 确认回调
        rabbitTemplate.setConfirmCallback((correlationData, ack, cause) -> {
            if (!(correlationData instanceof RabbitCorrelationData rabbitCorrelationData)) {
                log.warn("非RabbitCorrelationData类型，忽略确认回调: {}", correlationData);
                return;
            }
            if (ack) {
                log.info("消息[{}]发送成功（交换机: {}）",
                        rabbitCorrelationData.getId(), rabbitCorrelationData.getExchangeName());
                // 成功后删除Redis备份（避免冗余）
                redisTemplate.delete(rabbitCorrelationData.getId());
            } else {
                log.error("消息[{}]发送失败（交换机: {}），原因: {}",
                        rabbitCorrelationData.getId(), rabbitCorrelationData.getExchangeName(), cause);
                retrySendMsg(rabbitCorrelationData, rabbitTemplate); // 投递失败重试
            }
        });
        // 返回回调
        rabbitTemplate.setReturnsCallback(returned -> {
            Message message = returned.getMessage();
            if (message == null) {
                log.error("路由失败的消息为空，忽略处理");
                return;
            }
            // 提取消息元数据（防御空指针）
            MessageProperties props = message.getMessageProperties();
            String correlationId = props.getHeader("correlation_id");
            Boolean isDelay = props.getHeader("is_delay");

            // 关键：延迟消息的NO_ROUTE是正常暂存，无需重发
            if (isDelay != null && isDelay) {
                log.info("延迟消息[{}]暂存中，忽略NO_ROUTE（交换机: {}, 路由键: {}）",
                        correlationId, returned.getExchange(), returned.getRoutingKey());
                return;
            }

            // 非延迟消息的路由失败：触发重发
            log.error("非延迟消息路由失败！correlationId: {}, replyCode: {}, replyText: {}, 交换机/路由键: {}/{}",
                    correlationId, returned.getReplyCode(), returned.getReplyText(),
                    returned.getExchange(), returned.getRoutingKey());

            // 构建CorrelationData并重试
            if (correlationId != null) {
                String correlationDataStr = (String) redisTemplate.opsForValue().get(correlationId);
                if (correlationDataStr != null) {
                    RabbitCorrelationData rabbitCorrelationData = JSON.parseObject(correlationDataStr, RabbitCorrelationData.class);
                    retrySendMsg(rabbitCorrelationData, rabbitTemplate);
                } else {
                    log.error("消息[{}]的元数据在Redis中不存在，无法重试", correlationId);
                }
            }
        });

        return rabbitTemplate;
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitAdmin amqpAdmin(CachingConnectionFactory connectionFactory) {
        return new RabbitAdmin(connectionFactory);
    }

    /**
     * 消息重新发送
     *
     * @param correlationData
     */
    private void retrySendMsg(CorrelationData correlationData, RabbitTemplate rabbitTemplate) {
        //获取相关数据
        RabbitCorrelationData rabbitCorrelationData = (RabbitCorrelationData) correlationData;
        //获取redis中存放重试次数
        //先重发，在写会到redis中次数
        int retryCount = rabbitCorrelationData.getRetryCount();
        if (retryCount >= 3) {
            //超过最大重试次数
            log.error("生产者超过最大重试次数，将失败的消息存入数据库用人工处理；给管理员发送邮件；给管理员发送短信；");
            return;
        }
        //重发消息
        sendMessage(rabbitCorrelationData, rabbitTemplate);
        //重发次数+1
        retryCount += 1;
        rabbitCorrelationData.setRetryCount(retryCount);
        redisTemplate.opsForValue().set(rabbitCorrelationData.getId(), JSON.toJSONString(rabbitCorrelationData), 10, TimeUnit.MINUTES);
        log.info("进行消息重发！");
    }

    private void sendMessage(RabbitCorrelationData rabbitCorrelationData, RabbitTemplate rabbitTemplate) {
        Objects.requireNonNull(rabbitCorrelationData.getExchangeName(), "交换机名称不能为空");
        Objects.requireNonNull(rabbitCorrelationData.getRoutingKey(), "路由键不能为空");
        Objects.requireNonNull(rabbitCorrelationData.getMessage(), "消息体不能为空");
        byte[] messageBody;
        if (rabbitCorrelationData.getMessage() instanceof String) {
            messageBody = JSON.toJSONString(rabbitCorrelationData.getMessage()).getBytes(StandardCharsets.UTF_8);
        } else {
            messageBody = JSON.toJSONString(rabbitCorrelationData).getBytes(StandardCharsets.UTF_8);
        }
        // .withBody(messageBody) 部分是 真正传递到消费者的
        // send参数中的rabbitCorrelationData只会在回调中使用，不会到消费者
        Message message = MessageBuilder
                .withBody(messageBody).setContentType(MessageProperties.CONTENT_TYPE_JSON).setContentEncoding(StandardCharsets.UTF_8.name())
                .setHeader("correlation_id", rabbitCorrelationData.getId())
                .setHeader("retry_count", rabbitCorrelationData.getRetryCount())
                .setHeader("is_delay", rabbitCorrelationData.isDelay())
                .build();
        if (rabbitCorrelationData.getDelayTime() != null) {
            message.getMessageProperties()
                    .setDelay(rabbitCorrelationData.getDelayTime());
        }
        rabbitTemplate.send(rabbitCorrelationData.getExchangeName(), rabbitCorrelationData.getRoutingKey(), message, rabbitCorrelationData);
    }

}
