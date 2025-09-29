package com.share.device.emqx;

import com.share.device.emqx.config.EmqxProperties;
import com.share.device.emqx.constants.EmqxConstants;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class EmqxClientWrapper {

    @Autowired
    private EmqxProperties emqxProperties;
    @Autowired
    private MqttCallback mqttCallback;

    private MqttClient client;

    @PostConstruct
    private void init() {
        MqttClientPersistence mqttClientPersistence = new MemoryPersistence();
        try {
            //新建客户端 参数：MQTT服务的地址，客户端名称，持久化
            client = new MqttClient(emqxProperties.getServerURI(), emqxProperties.getClientId(), mqttClientPersistence);
            // 设置回调
            client.setCallback(mqttCallback);
            // 建立连接
            connect();


        } catch (MqttException e) {
            log.info("MqttClient创建失败");
            throw new RuntimeException(e);
        }
    }

    private void connect() {
        try {
            MqttConnectOptions options = mqttConnectOptions();
            client.connect(options);
            log.info("连接成功。。。。。。。");

            //订阅topic
            client.subscribe(new String[]{EmqxConstants.TOPIC_POWERBANK_CONNECTED, EmqxConstants.TOPIC_POWERBANK_UNLOCK, EmqxConstants.TOPIC_PROPERTY_POST});

        } catch (MqttException e) {
            throw new RuntimeException(e);
        }

    }

    private MqttConnectOptions mqttConnectOptions() {
        MqttConnectOptions mqttConnectOptions = new MqttConnectOptions();
        mqttConnectOptions.setPassword(emqxProperties.getPassword().toCharArray());
        mqttConnectOptions.setUserName(emqxProperties.getUsername());
        mqttConnectOptions.setAutomaticReconnect(true);//是否自动重新连接
        mqttConnectOptions.setCleanSession(true);//是否清除之前的连接信息
        mqttConnectOptions.setConnectionTimeout(emqxProperties.getConnectionTimeout());//连接超时时间
        mqttConnectOptions.setKeepAliveInterval(emqxProperties.getKeepAliveInterval());//心跳
        return mqttConnectOptions;
    }


    public void publish(String topic, String data) {
        MqttMessage mqttMessage = new MqttMessage(data.getBytes());
        mqttMessage.setQos(2);
        try {
            client.publish(topic, mqttMessage);
        } catch (MqttException e) {
            log.error("发送消息失败，topic:" + topic);
            throw new RuntimeException(e);
        }
    }


}
