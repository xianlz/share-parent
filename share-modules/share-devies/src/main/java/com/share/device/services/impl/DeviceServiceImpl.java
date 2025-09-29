package com.share.device.services.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.RandomUtil;
import com.alibaba.fastjson.JSONObject;
import com.share.api.domain.OrderInfo;
import com.share.api.feign.IOrderFeign;
import com.share.common.core.exception.ServiceException;
import com.share.common.core.utils.StringUtils;
import com.share.common.core.utils.bean.BeanUtils;
import com.share.device.domain.*;
import com.share.device.emqx.EmqxClientWrapper;
import com.share.device.emqx.constants.EmqxConstants;
import com.share.device.services.*;
import com.share.device.vo.AvailablePowerBankVo;
import com.share.device.vo.ScanChargeVo;
import com.share.device.vo.StationVo;
import com.share.rule.api.feign.IFeeRuleFeign;
import com.share.rule.domain.FeeRule;
import com.share.user.api.domain.UserInfo;
import com.share.user.api.feign.IUserFeign;
import lombok.AllArgsConstructor;
import org.springframework.data.geo.Circle;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.Metrics;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class DeviceServiceImpl implements IDeviceService {

    private final MongoTemplate mongoTemplate;
    private final IStationService stationService;
    private final ICabinetService cabinetService;
    private final IMapService mapService;
    private final IFeeRuleFeign feeRuleFeign;
    private final IUserFeign userFeign;
    private final IOrderFeign orderFeign;
    private final EmqxClientWrapper emqxClientWrapper;
    private final ICabinetSlotService cabinetSlotService;
    private final IPowerBankService powerBankService;

    @Override
    public List<StationVo> nearbyStation(String latitude, String longitude, Integer searchPcRadius) {
        GeoJsonPoint point = new GeoJsonPoint(Double.valueOf(longitude), Double.valueOf(latitude));
        Distance radius = new Distance(searchPcRadius, Metrics.KILOMETERS);
        //画圆
        Circle circle = new Circle(point, radius);
        //查询以指定经纬度以及半径内的数据
        Query query = new Query();
        query.addCriteria(Criteria.where("location").withinSphere(circle));
        List<StationLocation> stationLocations = mongoTemplate.find(query, StationLocation.class);
        if (stationLocations == null || stationLocations.size() == 0) {
            return new ArrayList<>();
        }
        //处理站点信息
        List<Long> stationIds = stationLocations.stream().map(StationLocation::getStationId).collect(Collectors.toList());
        List<Station> stationList = stationService.listByIds(stationIds);
        List<Long> cabinetIds = stationList.stream().map(Station::getCabinetId).collect(Collectors.toList());
        Map<Long, Cabinet> cabinetListMap = cabinetService.listByIds(cabinetIds).stream().collect(Collectors.toMap(Cabinet::getId, Cabinet -> Cabinet));
        //查询费用规则信息
        String feeRuleIds = stationList.stream().map(Station -> Station.getFeeRuleId().toString()).collect(Collectors.joining(","));
        List<FeeRule> data = feeRuleFeign.getFeeRuleList(feeRuleIds).getData();
        Map<Long, String> feeRulesMap = new HashMap<>();
        if (data != null || data.size() != 0) {
            feeRulesMap = data.stream().collect(Collectors.toMap(FeeRule::getId, FeeRule::getDescription));
        }
        List<StationVo> stationVos = new ArrayList<>();
        for (Station station : stationList) {
            StationVo stationVo = new StationVo();
            BeanUtils.copyProperties(station, stationVo);
            Cabinet cabinet = cabinetListMap.get(station.getCabinetId());
            //设置距离
            Double distance = mapService.calculateDistance(longitude, latitude, station.getLongitude().toString(), station.getLatitude().toString());
//            try {
//                //为满足并发限制，认为降低秒并发量
//                Thread.sleep(300);
//            } catch (InterruptedException e) {
//                throw new RuntimeException(e);
//            }
            stationVo.setDistance(distance);
            //设置站点费用规则
            String description = feeRulesMap.get(station.getFeeRuleId());
            stationVo.setFeeRule(description);
            //可用充电宝数量大于0，可借用
            if (cabinet.getAvailableNum() > 0) {
                stationVo.setIsUsable("1");
            } else {
                stationVo.setIsUsable("0");
            }
            // 获取空闲插槽数量大于0，可归还
            if (cabinet.getFreeSlots() > 0) {
                stationVo.setIsReturn("1");
            } else {
                stationVo.setIsReturn("0");
            }
            stationVos.add(stationVo);
        }

        return stationVos;
    }

    @Override
    public StationVo getStation(Long id, String latitude, String longitude) {
        Station station = stationService.getById(id);
        Double distance = mapService.calculateDistance(longitude, latitude, station.getLongitude().toString(), station.getLatitude().toString());
        StationVo stationVo = new StationVo();
        //设置距离信息
        BeanUtils.copyProperties(station, stationVo);
        stationVo.setDistance(distance);
        Cabinet cabinet = cabinetService.getById(station.getCabinetId());
        //是否可借用
        stationVo.setIsUsable(cabinet.getAvailableNum() > 0 ? "1" : "0");
        //是否可归还
        stationVo.setIsReturn(cabinet.getFreeSlots() > 0 ? "1" : "0");
        //费用规则
        FeeRule feeRule = feeRuleFeign.getFeeRule(station.getFeeRuleId()).getData();
        stationVo.setFeeRule(feeRule.getDescription());
        return stationVo;
    }


    @Override
    public ScanChargeVo scanCharge(String cabinetNo) {
        ScanChargeVo scanChargeVo = new ScanChargeVo();
        //1.获取用户，判断是否能免押金
        UserInfo userInfo = userFeign.currentUserInfo().getData();
        if (null == userInfo) {
            throw new ServiceException("获取用户信息失败");
        }
        //2.判断用户是否有未完成的订单
        OrderInfo orderInfo = orderFeign.getNoFinishOrder(userInfo.getId()).getData();
        if (orderInfo != null) {
            if (null != orderInfo) {
                if ("0".equals(orderInfo.getStatus())) {
                    scanChargeVo.setStatus("2");
                    scanChargeVo.setMessage("有未归还充电宝，请归还后使用");
                    return scanChargeVo;
                }
                if ("1".equals(orderInfo.getStatus())) {
                    scanChargeVo.setStatus("3");
                    scanChargeVo.setMessage("有未支付订单，去支付");
                    return scanChargeVo;
                }
            }
        }
        //3.从柜机里返回最优选充电宝
        AvailablePowerBankVo availableProwerBankVo = this.checkAvailablePowerBank(cabinetNo);
        if (null == availableProwerBankVo) {
            throw new ServiceException("无可用充电宝");
        }
        if (availableProwerBankVo.getErrMessage() != null) {
            throw new ServiceException(availableProwerBankVo.getErrMessage());
        }
        if (!StringUtils.isEmpty(availableProwerBankVo.getErrMessage())) {
            throw new ServiceException(availableProwerBankVo.getErrMessage());
        }
        //4.弹出充电宝
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("uId", userInfo.getId());
        jsonObject.put("mId", "mm" + RandomUtil.randomString(8));
        jsonObject.put("pNo", availableProwerBankVo.getPowerBankNo());
        jsonObject.put("sNo", availableProwerBankVo.getSlotNo());
        jsonObject.put("cNo", cabinetNo);
        emqxClientWrapper.publish(EmqxConstants.TOPIC_SCAN_SUBMIT, jsonObject.toString());
        //5·返回结果数据
        scanChargeVo.setStatus("1");
        return scanChargeVo;
    }

    private AvailablePowerBankVo checkAvailablePowerBank(String cabinetNo) {
        AvailablePowerBankVo availablePowerBankVo = new AvailablePowerBankVo();
        //查询柜机
        Cabinet cabinet = cabinetService.getCabinetByNo(cabinetNo);
        if (cabinet == null) {
            availablePowerBankVo.setErrMessage("为查询到编号：" + cabinetNo + "柜机");
            return availablePowerBankVo;
        }
        //根据柜机查询插槽
        List<CabinetSlot> cabinetSlotList = cabinetSlotService.getCabinetSlotByCabinetId(cabinet.getId());
        if (StringUtils.isEmpty(cabinetSlotList)) {
            availablePowerBankVo.setErrMessage("柜机" + cabinetNo + "未匹配到插槽");
            return availablePowerBankVo;
        }
        //根据插槽获得最优充电宝
        List<Long> powerBankIds = cabinetSlotList.stream().filter(CabinetSlot -> CabinetSlot.getPowerBankId() != null).map(CabinetSlot::getPowerBankId).collect(Collectors.toList());
        List<PowerBank> powerBanks = powerBankService.listByIds(powerBankIds);
        powerBanks = powerBanks.stream().filter(PowerBank -> "1".equals(PowerBank.getStatus())).toList();
        if (StringUtils.isEmpty(powerBanks)) {
            availablePowerBankVo.setErrMessage("柜机" + cabinetNo + "五可用充电宝");
            return availablePowerBankVo;
        }
        PowerBank powerBank = CollectionUtil.sort(powerBanks, (pb1, pb2) -> pb2.getElectricity().compareTo(pb1.getElectricity())).get(0);
        //锁定柜机卡槽
        CabinetSlot cabinetSlot = cabinetSlotList.stream().filter(CabinetSlot -> CabinetSlot.getPowerBankId().equals(powerBank.getId())).toList().get(0);
        cabinetSlot.setStatus("2");
        cabinetSlotService.updateById(cabinetSlot);
        availablePowerBankVo.setSlotNo(cabinetSlot.getSlotNo());
        availablePowerBankVo.setPowerBankNo(powerBank.getPowerBankNo());
        return availablePowerBankVo;
    }


}
