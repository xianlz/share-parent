package com.share.device.emqx.handler;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.share.api.constants.OrderConstants;
import com.share.api.vo.EndOrderVo;
import com.share.common.core.constant.DeviceConstants;
import com.share.common.core.utils.StringUtils;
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
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Date;
import java.util.UUID;
import java.util.concurrent.TimeUnit;


@Component
@Slf4j
@MyEmqx(topic = EmqxConstants.TOPIC_POWERBANK_CONNECTED)
@AllArgsConstructor
public class PowerBankConnectedHandler implements MassageHandler {

    private final RedisTemplate redisTemplate;
    private final RabbitMqService rabbitMqService;
    private final ICabinetService cabinetService;
    private final IPowerBankService powerBankService;
    private final ICabinetSlotService cabinetSlotService;
    private final IStationService stationService;

    @Override
    public void handleMessage(JSONObject message) {
        log.info("handleMessage: {}", message.toJSONString());
        //消息编号
        String messageNo = message.getString("mNo");
        //防止重复请求
        String key = "powerBank:connected:" + messageNo;
        boolean isExist = redisTemplate.opsForValue().setIfAbsent(key, messageNo, 1, TimeUnit.HOURS);
        if (!isExist) {
            log.info("重复请求: {}", message.toJSONString());
            return;
        }
        //柜机编号
        String cabinetNo = message.getString("cNo");
        //充电宝编号
        String powerBankNo = message.getString("pNo");
        //插槽编号
        String slotNo = message.getString("sNo");
        //当前电量
        BigDecimal electricity = message.getBigDecimal("ety");
        if (StringUtils.isEmpty(cabinetNo)
                || StringUtils.isEmpty(powerBankNo)
                || StringUtils.isEmpty(slotNo)
                || null == electricity) {
            log.info("参数为空: {}", message.toJSONString());
            return;
        }

        //获取柜机
        Cabinet cabinet = cabinetService.getCabinetByNo(cabinetNo);
        // 获取充电宝
        PowerBank powerBank = powerBankService.getOne(new LambdaQueryWrapper<PowerBank>().eq(PowerBank::getPowerBankNo, powerBankNo));
        // 获取插槽
        CabinetSlot cabinetSlot = cabinetSlotService.getOne(new LambdaQueryWrapper<CabinetSlot>().eq(CabinetSlot::getSlotNo, slotNo).eq(CabinetSlot::getCabinetId, cabinet.getId()));
        //更新充电宝电量与状态
        powerBank.setElectricity(electricity);
        //电量大于可用最低值
        // 状态（0:未投放 1：可用 2：已租用 3：充电中 4：故障）
        if (electricity.compareTo(DeviceConstants.ELECTRICITY_MIN) > 0) {
            powerBank.setStatus("1");
        } else {
            powerBank.setStatus("3");
        }
        powerBankService.updateById(powerBank);
        //更新插槽状态
        cabinetSlot.setPowerBankId(powerBank.getId());
        cabinetSlot.setStatus("1");
        cabinetSlotService.updateById(cabinetSlot);
        //更新柜机信息
        int freeSlots = cabinet.getFreeSlots() - 1;
        cabinet.setFreeSlots(freeSlots);
        int usedSlots = cabinet.getUsedSlots() + 1;
        cabinet.setUsedSlots(usedSlots);
        //可以借用
        if ("1".equals(powerBank.getStatus())) {
            int availableNum = cabinet.getAvailableNum() + 1;
            cabinet.setAvailableNum(availableNum);
        }
        cabinetService.updateById(cabinet);
        // 获取站点
        Station station = stationService.getOne(new LambdaQueryWrapper<Station>().eq(Station::getCabinetId, cabinet.getId()));
        // 构建结束订单对象
        String uuid = UUID.randomUUID().toString();
        EndOrderVo endOrderVo = new EndOrderVo();
        endOrderVo.setMessageNo(uuid);
        endOrderVo.setEndTime(new Date());
        endOrderVo.setEndStationId(station.getId());
        endOrderVo.setEndStationName(station.getName());
        endOrderVo.setEndCabinetNo(cabinetNo);
        endOrderVo.setPowerBankNo(powerBankNo);
        //构建消息发送元数据
        RabbitCorrelationData correlationData = new RabbitCorrelationData();
        correlationData.setMessage(endOrderVo);
        correlationData.setExchangeName(OrderConstants.EXCHANGE_ORDER);
        correlationData.setRoutingKey(OrderConstants.ROUTING_END_ORDER);
        correlationData.setId(uuid);
        //发送信息
        rabbitMqService.sendMessage(correlationData, null);
    }
}
