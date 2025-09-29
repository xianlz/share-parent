package com.share.mq.rabbit.dto;

import com.share.mq.model.MessageModel;
import com.share.mq.rabbit.constants.MqConstants;
import lombok.Data;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Exchange;
import org.springframework.amqp.rabbit.connection.CorrelationData;

@Data
public class RabbitCorrelationData extends CorrelationData implements MessageModel {
    //消息体
    private Object message;
    //交换机名称
    private String exchangeName;
    //路由键
    private String routingKey;
    //重试次数
    private int retryCount = 0;
    //是否延迟消息
    private boolean isDelay ;
    //延迟时长
    private Integer delayTime ;
    //交换机类型
    private MqConstants.ExchangeType exchangeType = MqConstants.ExchangeType.DIRECT_EXCHANGE;

}
