package com.share.order.rabbitmq.listener;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.rabbitmq.client.Channel;
import com.share.api.constants.OrderConstants;
import com.share.api.vo.EndOrderVo;
import com.share.api.vo.SubmitOrderVo;
import com.share.order.service.IOrderInfoService;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

@Component
@Slf4j
@AllArgsConstructor
public class OrderListener {

    private final RedisTemplate redisTemplate;
    private final IOrderInfoService orderInfoService;

    @SneakyThrows
    @RabbitListener(
            bindings = @QueueBinding(
                    exchange = @Exchange(value = OrderConstants.EXCHANGE_ORDER, durable = "true"),
                    value = @Queue(value = OrderConstants.EXCHANGE_ORDER + StringPool.DOT + OrderConstants.ROUTING_END_ORDER + ".queue", durable = "true"),
                    key = OrderConstants.ROUTING_END_ORDER
            )

    )
    public void endOrder(EndOrderVo endOrderVo, Message message, Channel channel) {
        log.info("[订单服务]归还充电宝消息：{}", JSONObject.toJSONString(endOrderVo));
        //防止重复请求
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        String messageNo = endOrderVo.getMessageNo();
        String key = "mq:" + OrderConstants.EXCHANGE_ORDER + StringPool.COLON + "push-" + messageNo;
        Boolean exists = redisTemplate.opsForValue().setIfAbsent(key, messageNo, 15, TimeUnit.MINUTES);
        if (!exists) {
            log.info("重复请求: {}", JSONObject.toJSONString(endOrderVo));
            channel.basicAck(deliveryTag, false);
            return;
        }

        //手动应答
        try {
            //结束订单
            orderInfoService.endOrder(endOrderVo);
            log.info("订单服务：订单结束成功，充电宝编号：{}  ", endOrderVo.getPowerBankNo());
            channel.basicAck(deliveryTag, false);
        } catch (IOException e) {
            log.error("订单服务：订单结束失败，充电宝编号：{}  ", endOrderVo.getPowerBankNo(), e);
            redisTemplate.delete(key);
            channel.basicNack(deliveryTag, false, true);
            throw new RuntimeException(e);
        }

    }


    @SneakyThrows
    @RabbitListener(
            bindings = @QueueBinding(
                    exchange = @Exchange(value = OrderConstants.EXCHANGE_ORDER, durable = "true"),
                    value = @Queue(value = OrderConstants.EXCHANGE_ORDER + StringPool.DOT + OrderConstants.ROUTING_SUBMIT_ORDER + ".queue", durable = "true"),
                    key = OrderConstants.ROUTING_SUBMIT_ORDER
            )

    )
    public void submitOrder(SubmitOrderVo submitOrderVo, Message message, Channel channel) {
        log.info("[订单服务]租借充电宝消息：{}", JSONObject.toJSONString(submitOrderVo));
        String messageNo = submitOrderVo.getMessageNo();
        String key = "mq:" + OrderConstants.EXCHANGE_ORDER + StringPool.COLON + "pop-" + messageNo;
        Boolean exists = redisTemplate.opsForValue().setIfAbsent(key, messageNo, 15, TimeUnit.MINUTES);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        if (!exists) {
            log.info("重复请求: {}", JSONObject.toJSONString(submitOrderVo));
            channel.basicAck(deliveryTag, false);
            return;
        }

        try {
            //保存订单
            Long orderId = orderInfoService.submitOrder(submitOrderVo);
            log.info("订单服务：订单新增成功，订单id:{}，订单编号：{}  ", orderId, messageNo);
            channel.basicAck(deliveryTag, false);
        } catch (IOException e) {
            log.error("订单服务：订单新增失败，充电宝编号：{}  ", submitOrderVo.getPowerBankNo(), e);
            redisTemplate.delete(key);
            channel.basicNack(deliveryTag, false, true);
            throw new RuntimeException(e);
        }
    }

}
