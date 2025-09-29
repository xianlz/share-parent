package com.share.device.emqx.handler;

import com.alibaba.fastjson.JSONObject;
import com.share.device.emqx.annotaion.MyEmqx;
import com.share.device.emqx.constants.EmqxConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;


@Component
@Slf4j
@MyEmqx(topic = EmqxConstants.TOPIC_POWERBANK_UNLOCK)
public class PropertyPostHandler implements MassageHandler {
    @Override
    public void handleMessage(JSONObject message) {
        log.info("handleMessage: {}", message.toJSONString());
    }
}
