package com.share.rule.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.share.rule.domain.FeeRule;
import com.share.rule.vo.FeeRuleRequest;
import com.share.rule.vo.FeeRuleResponse;

public interface IFeeRuleService extends IService<FeeRule> {
    FeeRuleResponse getFeeRule(FeeRuleRequest request);
}
