package com.share.order.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.time.temporal.Temporal;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.share.api.domain.OrderBill;
import com.share.api.vo.EndOrderVo;
import com.share.api.vo.SubmitOrderVo;
import com.share.common.core.utils.StringUtils;
import com.share.common.data.service.impl.BaseServiceImpl;
import com.share.order.mapper.OrderBillMapper;
import com.share.rule.api.feign.IFeeRuleFeign;
import com.share.rule.domain.FeeRule;
import com.share.rule.vo.FeeRuleRequest;
import com.share.rule.vo.FeeRuleResponse;
import com.share.user.api.domain.UserInfo;
import com.share.user.api.feign.IUserFeign;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.share.order.mapper.OrderInfoMapper;
import com.share.api.domain.OrderInfo;
import com.share.order.service.IOrderInfoService;

/**
 * 订单Service业务层处理
 *
 * @author xxx
 * @date 2025-09-17
 */
@Service
@AllArgsConstructor
public class OrderInfoServiceImpl extends BaseServiceImpl<OrderInfoMapper, OrderInfo> implements IOrderInfoService {

    private final OrderInfoMapper orderInfoMapper;
    private final IFeeRuleFeign feeRuleFeign;
    private final IUserFeign userFeign;
    private final OrderBillMapper orderBillMapper;

    /**
     * 查询订单列表
     *
     * @param orderInfo 订单
     * @return 订单
     */
    @Override
    public List<OrderInfo> selectOrderInfoList(OrderInfo orderInfo) {
        return orderInfoMapper.selectOrderInfoList(orderInfo);
    }

    @Override
    public OrderInfo getNoFinishOrder(Long userId) {
        OrderInfo orderInfo = this.getOne(new LambdaQueryWrapper<OrderInfo>()
                .eq(OrderInfo::getUserId, userId)
                .in(OrderInfo::getStatus, Arrays.asList("0", "1"))
                .orderByDesc(OrderInfo::getId)
                .last("limit 1 ")
        );
        return orderInfo;
    }

    @Override
    public OrderInfo selectOrderInfoById(Long id) {
        return getById(id);
    }

    @Override
    public Long submitOrder(SubmitOrderVo submitOrderVo) {
        OrderInfo orderInfo = new OrderInfo();
        orderInfo.setUserId(submitOrderVo.getUserId());
        UserInfo userInfo = userFeign.getById(submitOrderVo.getUserId()).getData();
        orderInfo.setNickname(userInfo.getNickname());
        orderInfo.setOrderNo(submitOrderVo.getMessageNo());
        orderInfo.setPowerBankNo(submitOrderVo.getPowerBankNo());
        orderInfo.setStartTime(new Date());
        orderInfo.setStartStationId(submitOrderVo.getStartStationId());
        orderInfo.setStartStationName(submitOrderVo.getStartStationName());
        orderInfo.setStartCabinetNo(submitOrderVo.getStartCabinetNo());

        //费用规则
        FeeRule feeRule = feeRuleFeign.getFeeRule(submitOrderVo.getFeeRuleId()).getData();
        orderInfo.setFeeRule(feeRule.getDescription());
        orderInfo.setFeeRuleId(feeRule.getId());

        orderInfo.setStatus("0");
        this.save(orderInfo);
        return orderInfo.getId();
    }

    @Override
    public void endOrder(EndOrderVo endOrderVo) {
        // 获取充电中的订单，如果存在，则结束订单； 如果不存在，则返回（初始化插入，无订单）
        OrderInfo orderInfo = getOne(new LambdaQueryWrapper<OrderInfo>()
                .eq(OrderInfo::getPowerBankNo, endOrderVo.getPowerBankNo())
                .eq(OrderInfo::getStatus, 0).orderByDesc(OrderInfo::getCreateTime)
                .last("limit 1"));
        if (orderInfo == null) {
            return;
        }
        orderInfo.setEndTime(endOrderVo.getEndTime());
        orderInfo.setEndStationId(endOrderVo.getEndStationId());
        orderInfo.setEndStationName(endOrderVo.getEndStationName());
        orderInfo.setEndCabinetNo(endOrderVo.getEndCabinetNo());
        Duration between = Duration.between(LocalDateTimeUtil.of(orderInfo.getStartTime()), LocalDateTimeUtil.of(orderInfo.getEndTime()));
        long seconds = between.getSeconds();
        BigDecimal duration = new BigDecimal(seconds).divide(new BigDecimal(60)).setScale(0, BigDecimal.ROUND_HALF_DOWN);
        orderInfo.setDuration(duration.longValue());
        // 费用计算
        FeeRuleResponse feeRuleResponse =  getFee(duration);
        orderInfoMapper.updateById(orderInfo);
        // 设置订单金额
        orderInfo.setDeductAmount(feeRuleResponse.getFreePrice());
        orderInfo.setRealAmount(feeRuleResponse.getTotalAmount());
        orderInfo.setTotalAmount(feeRuleResponse.getTotalAmount());
        if (orderInfo.getRealAmount().subtract(new BigDecimal(0)).doubleValue() == 0) {
            orderInfo.setStatus("2");
        } else {
            orderInfo.setStatus("1");
        }
        // 插入免费订单账单
        OrderBill freeOrderBill = new OrderBill();
        freeOrderBill.setOrderId(orderInfo.getId());
        freeOrderBill.setBillItem(feeRuleResponse.getFreeDescription());
        freeOrderBill.setBillAmount(new BigDecimal(0));
        orderBillMapper.insert(freeOrderBill);
        // 插入超出免费订单账单
        if (feeRuleResponse.getExceedPrice().doubleValue() > 0) {
            OrderBill exceedOrderBill = new OrderBill();
            exceedOrderBill.setOrderId(orderInfo.getId());
            exceedOrderBill.setBillItem(feeRuleResponse.getExceedDescription());
            exceedOrderBill.setBillAmount(feeRuleResponse.getExceedPrice());
            orderBillMapper.insert(exceedOrderBill);
        }

    }

    @Override
    public List<OrderInfo> pageListByUserId(Long userId) {
        List<OrderInfo> orderInfos = list(new LambdaQueryWrapper<OrderInfo>().eq(OrderInfo::getUserId, userId).orderByDesc(OrderInfo::getCreateTime));
        orderInfos.forEach(orderInfo -> {
            String status = orderInfo.getStatus();
            if ("0".equals(status)) {
                LocalDateTime startTime = LocalDateTimeUtil.of(orderInfo.getStartTime());
                LocalDateTime now = LocalDateTime.now();
                BigDecimal mites = new BigDecimal(Duration.between(startTime, now).getSeconds()).divide(new BigDecimal("60"), 0, RoundingMode.UP);
                if (mites.compareTo(new BigDecimal("5")) < 0) {
                    orderInfo.setDeductAmount(BigDecimal.ZERO);
                    orderInfo.setRealAmount(BigDecimal.ZERO);
                    orderInfo.setTotalAmount(BigDecimal.ZERO);
                } else {
                    FeeRuleResponse feeRuleResponse =  getFee(mites);
                    orderInfo.setDeductAmount(feeRuleResponse.getFreePrice());
                    orderInfo.setRealAmount(feeRuleResponse.getTotalAmount());
                    orderInfo.setTotalAmount(feeRuleResponse.getTotalAmount());
                }
            }
        });
        return orderInfos;
    }

    @Override
    public OrderInfo orderInfo(Long id) {
        OrderInfo orderInfo = getById(id);
        String status = orderInfo.getStatus();
        if ("0".equals(status)) {
            LocalDateTime startTime = LocalDateTimeUtil.of(orderInfo.getStartTime());
            LocalDateTime now = LocalDateTime.now();
            BigDecimal mites = new BigDecimal(Duration.between(startTime, now).getSeconds()).divide(new BigDecimal("60"), 0, RoundingMode.UP);
            if (mites.compareTo(new BigDecimal("5")) < 0) {
                orderInfo.setDeductAmount(BigDecimal.ZERO);
                orderInfo.setRealAmount(BigDecimal.ZERO);
                orderInfo.setTotalAmount(BigDecimal.ZERO);
            } else {
                FeeRuleResponse feeRuleResponse =  getFee(mites);
                orderInfo.setDeductAmount(feeRuleResponse.getFreePrice());
                orderInfo.setRealAmount(feeRuleResponse.getTotalAmount());
                orderInfo.setTotalAmount(feeRuleResponse.getTotalAmount());
            }
        }
        return orderInfo;
    }

    private FeeRuleResponse getFee(BigDecimal mites) {
        FeeRuleRequest feeRuleRequest = new FeeRuleRequest();
        feeRuleRequest.setDurations(mites.divide(new BigDecimal(60)).setScale(0, RoundingMode.UP).intValue());
        feeRuleRequest.setExceedHours(mites.subtract(new BigDecimal("5")).divide(new BigDecimal(60)).setScale(0, RoundingMode.UP).intValue());
        return feeRuleFeign.getFeeRuleAmount(feeRuleRequest).getData();
    }


}
