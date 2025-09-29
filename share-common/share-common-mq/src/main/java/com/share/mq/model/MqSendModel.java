package com.share.mq.model;

public interface MqSendModel {


    /**
     *
     * @param messageModel 消息体
     * @param delaySeconds 延迟秒数
     * @return
     */
    boolean sendMessage(MessageModel messageModel , Integer delaySeconds);

}
