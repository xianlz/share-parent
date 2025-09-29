package com.share.mq.rabbit.constants;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;

public interface MqConstants {


    @Getter
    @AllArgsConstructor
    enum ExchangeType {

        /**
         * 精确路由键匹配 一对一通信、精确路由
         */
        DIRECT_EXCHANGE("direct"),
        /**
         * 通配符路由键匹配 按主题 / 类别路由（如日志）
         */
        TOPIC_EXCHANGE("topic"),
        /**
         * （广播）广播通知、多队列同步
         */
        FANOUT_EXCHANGE("fanout"),

        /**
         * 消息头信息匹配 复杂多条件路由（较少用）
         */
        HEADERS_EXCHANGE("headers"),

        /**
         * 延迟时间 + 基础路由规则中延迟任务、定时投递
         */
//        DELAY_EXCHANGE("delay"),

        ;
        private String name;


    }
}
