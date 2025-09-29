package com.share.rule.service.impl;


import com.share.common.data.service.impl.BaseServiceImpl;
import com.share.rule.domain.FeeRule;
import com.share.rule.mapper.FeeRuleMapper;
import com.share.rule.service.IFeeRuleService;
import com.share.rule.vo.FeeRuleRequest;
import com.share.rule.vo.FeeRuleResponse;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@AllArgsConstructor
public class FeeRuleServiceImpl extends BaseServiceImpl<FeeRuleMapper, FeeRule> implements IFeeRuleService {

    @Override
    public FeeRuleResponse getFeeRule(FeeRuleRequest feeRuleRequest) {
        //前5分钟免费5分钟后，每小时3元，24小时35元，不足1小时按1小时算 ,  超过24小时99元
        Integer durations = feeRuleRequest.getDurations();
        FeeRuleResponse ruleResponse = new FeeRuleResponse();
        if (durations < 5){
            ruleResponse.setTotalAmount(new BigDecimal("0"));
            ruleResponse.setFreePrice(new BigDecimal("0"));
            ruleResponse.setFreeDescription("前5分钟免费5分钟");
            ruleResponse.setExceedPrice(new BigDecimal("0"));
            ruleResponse.setExceedDescription("未超过免费时间数");
            return ruleResponse;
        }
        Integer exceedHours = feeRuleRequest.getExceedHours();
        if (exceedHours > 24){
            ruleResponse.setTotalAmount(new BigDecimal("99"));
            ruleResponse.setFreePrice(new BigDecimal("0"));
            ruleResponse.setFreeDescription("前5分钟免费5分钟");
            ruleResponse.setExceedPrice(new BigDecimal("99"));
            ruleResponse.setExceedDescription("超过24小时99元");
            return ruleResponse;
        }
        Double amount = exceedHours * 3.0 ;
        ruleResponse.setTotalAmount( amount>= 35 ? new BigDecimal("35") : new BigDecimal(amount));
        ruleResponse.setFreePrice(new BigDecimal("0"));
        ruleResponse.setFreeDescription("前5分钟免费5分钟");
        ruleResponse.setExceedPrice(new BigDecimal(amount));
        ruleResponse.setExceedDescription("每小时3元，24小时35元，不足1小时按1小时算");
        return ruleResponse;
    }
}
