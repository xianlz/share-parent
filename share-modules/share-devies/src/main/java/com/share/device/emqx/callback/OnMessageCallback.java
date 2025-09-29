package com.share.device.emqx.callback;

import com.alibaba.fastjson.JSONObject;
import com.share.device.emqx.factory.MessageHandlerFactory;
import com.share.device.emqx.handler.MassageHandler;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.MqttCallback;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@AllArgsConstructor
public class OnMessageCallback implements MqttCallback {

    private final MessageHandlerFactory messageHandlerFactoryImpl;

    @Override
    public void connectionLost(Throwable throwable) {
        // 连接丢失后，一般在这里面进行重连
        log.warn("连接断开，可以做重连" + throwable);
    }

    @Override
    public void messageArrived(String topic, MqttMessage message) {
        // subscribe后得到的消息会执行到这里面
        log.info("接收消息主题:" + topic);
        log.info("接收消息Qos:" + message.getQos());
        log.info("接收消息内容:" + new String(message.getPayload()));

        //根据topic获取相应的消息处理类
        MassageHandler massageHandler = messageHandlerFactoryImpl.getMassageHandler(topic);
        if (null != massageHandler) {
            String content = new String(message.getPayload());
            massageHandler.handleMessage(JSONObject.parseObject(content));
        }
    }

    @Override
    public void deliveryComplete(IMqttDeliveryToken token) {
        log.info("deliveryComplete---------" + token.isComplete());
    }
}
