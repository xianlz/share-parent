package com.share.device.emqx.handler;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.share.api.constants.OrderConstants;
import com.share.api.vo.SubmitOrderVo;
import com.share.common.core.utils.StringUtils;
import com.share.common.core.utils.uuid.UUID;
import com.share.device.domain.Cabinet;
import com.share.device.domain.CabinetSlot;
import com.share.device.domain.PowerBank;
import com.share.device.domain.Station;
import com.share.device.emqx.annotaion.MyEmqx;
import com.share.device.emqx.constants.EmqxConstants;
import com.share.device.services.ICabinetService;
import com.share.device.services.ICabinetSlotService;
import com.share.device.services.IPowerBankService;
import com.share.device.services.IStationService;
import com.share.mq.rabbit.dto.RabbitCorrelationData;
import com.share.mq.rabbit.service.RabbitMqService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.TimeoutUtils;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@MyEmqx(topic = EmqxConstants.TOPIC_POWERBANK_UNLOCK)
@Component
@Slf4j
@AllArgsConstructor
public class PowerBankUnlockHandler implements MassageHandler {

    private final RedisTemplate redisTemplate;
    private final ICabinetService cabinetService;
    private final ICabinetSlotService cabinetSlotService;
    private final IPowerBankService powerBankService;
    private final IStationService stationService;
    private final RabbitMqService rabbitMqService;

    /**
     * 充电宝弹出后后续操作
     *
     * @param message
     */
    @Override
    public void handleMessage(JSONObject message) {
        log.info("handleMessage: {}", message.toJSONString());
        //消息编号
        String messageNo = message.getString("mNo");
        //柜机编号
        String cabinetNo = message.getString("cNo");
        //充电宝编号
        String powerBankNo = message.getString("pNo");
        //插槽编号
        String slotNo = message.getString("sNo");
        //用户id
        Long userId = message.getLong("uId");
        if (StringUtils.isEmpty(cabinetNo)
                || StringUtils.isEmpty(powerBankNo)
                || StringUtils.isEmpty(slotNo)
                || null == userId) {
            log.info("参数为空: {}", message.toJSONString());
            return;
        }
        //防止重复请求
        String lockKey = "powerBank:unlock" + messageNo;
        Boolean lock = redisTemplate.opsForValue().setIfAbsent(lockKey, messageNo, 1, TimeUnit.HOURS);
        if (!lock) {
            log.info("重复请求: {}", message.toJSONString());
            return;
        }
        //获取柜机
        Cabinet cabinet = cabinetService.getCabinetByNo(cabinetNo);
        // 获取充电宝
        PowerBank powerBank = powerBankService.getOne(new LambdaQueryWrapper<PowerBank>().eq(PowerBank::getPowerBankNo, powerBankNo));
        // 获取插槽
        CabinetSlot cabinetSlot = cabinetSlotService.getOne(new LambdaQueryWrapper<CabinetSlot>().eq(CabinetSlot::getSlotNo, slotNo).eq(CabinetSlot::getCabinetId, cabinet.getId()));
        // 获取站点
        Station station = stationService.getOne(new LambdaQueryWrapper<Station>().eq(Station::getCabinetId, cabinet.getId()));
        //更新充电宝状态
        // 状态（0:未投放 1：可用 2：已租用 3：充电中 4：故障）
        powerBank.setStatus("2");
        powerBankService.updateById(powerBank);
        //更新插槽状态
        // 状态（1：占用 0：空闲）
        cabinetSlot.setStatus("0");
        cabinetSlotService.updateById(cabinetSlot);
        //更新柜机信息
        Integer availableNum = cabinet.getAvailableNum();
        Integer freeSlots = cabinet.getFreeSlots();
        Integer usedSlots = cabinet.getUsedSlots();
        cabinet.setAvailableNum(availableNum - 1);
        cabinet.setFreeSlots(freeSlots + 1);
        cabinet.setUsedSlots(usedSlots - 1);
        //发送消息构建订单
        SubmitOrderVo submitOrderVo = new SubmitOrderVo();
        String uuid = UUID.randomUUID().toString();
        submitOrderVo.setMessageNo(uuid);
        submitOrderVo.setUserId(userId);
        submitOrderVo.setPowerBankNo(powerBankNo);
        submitOrderVo.setStartStationId(station.getId());
        submitOrderVo.setStartStationName(station.getName());
        submitOrderVo.setStartCabinetNo(cabinetNo);
        submitOrderVo.setFeeRuleId(station.getFeeRuleId());
        RabbitCorrelationData rabbitCorrelationData = new RabbitCorrelationData();
        rabbitCorrelationData.setMessage(submitOrderVo);
        rabbitCorrelationData.setExchangeName(OrderConstants.EXCHANGE_ORDER);
        rabbitCorrelationData.setRoutingKey(OrderConstants.ROUTING_SUBMIT_ORDER);
        rabbitCorrelationData.setId(uuid);
        rabbitMqService.sendMessage(rabbitCorrelationData , null);

    }
}
