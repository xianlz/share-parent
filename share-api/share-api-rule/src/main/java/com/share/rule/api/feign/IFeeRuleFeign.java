package com.share.rule.api.feign;

import com.share.common.core.constant.ServiceNameConstants;
import com.share.common.core.domain.R;
import com.share.rule.domain.FeeRule;
import com.share.rule.vo.FeeRuleRequest;
import com.share.rule.vo.FeeRuleResponse;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(contextId = "feeRuleFeign",
        name = ServiceNameConstants.RULE_SERVICE,
        fallbackFactory = FeeRuleFeignFallback.class
)
public interface IFeeRuleFeign {

    String PREFIX = "/feeRule";
    String GET_FEE_RULE_LIST = PREFIX + "/getFeeRuleList";
    String GET_FEE_RULE = PREFIX + "/getFeeRule/{id}";

    String GET_FEE_RULE_AMOUNT = PREFIX + "/get-feeRule-amount";

    @Operation(summary = "批量获取费用规则信息")
    @GetMapping(value = GET_FEE_RULE_LIST)
    R<List<FeeRule>> getFeeRuleList(@RequestParam("feeRuleIds") String feeRuleIds);

    @Operation(summary = "获取费用规则详细信息")
    @GetMapping(value = GET_FEE_RULE)
    R<FeeRule> getFeeRule(@PathVariable("id") Long id);


    @Operation(summary = "根据时长计算费用")
    @PostMapping(value = GET_FEE_RULE_AMOUNT)
    R<FeeRuleResponse> getFeeRuleAmount(@RequestBody FeeRuleRequest feeRuleRequest);

}
