package com.share.rule.api.feign;

import com.share.common.core.domain.R;
import com.share.rule.domain.FeeRule;
import com.share.rule.vo.FeeRuleRequest;
import com.share.rule.vo.FeeRuleResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
public class FeeRuleFeignFallback implements FallbackFactory<IFeeRuleFeign> {
    @Override
    public IFeeRuleFeign create(Throwable cause) {
        return new IFeeRuleFeign() {
            @Override
            public R<List<FeeRule>> getFeeRuleList(String feeRuleIds) {
                log.error("远程调用接口失败：" + cause);
                return R.fail("远程调用接口失败：" + cause.getMessage());
            }

            @Override
            public R<FeeRule> getFeeRule(Long id) {
                log.error("远程调用接口失败：" + cause);
                return R.fail("远程调用接口失败：" + cause.getMessage());
            }

            @Override
            public R<FeeRuleResponse> getFeeRuleAmount(FeeRuleRequest feeRuleRequest) {
                log.error("远程调用接口失败：" + cause);
                return R.fail("远程调用接口失败：" + cause.getMessage());
            }
        };
    }
}
