package com.share.rule.api.feign;

import com.share.common.core.domain.R;
import com.share.common.core.utils.ServletUtils;
import com.share.common.security.annotation.InnerAuth;
import com.share.rule.domain.FeeRule;
import com.share.rule.service.IFeeRuleService;
import com.share.rule.vo.FeeRuleRequest;
import com.share.rule.vo.FeeRuleResponse;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@Slf4j
@RestController
@AllArgsConstructor
public class FeeRuleFeignClient implements IFeeRuleFeign {

    private final IFeeRuleService feeRuleService;


    @Override
    @Operation(summary = "批量获取费用规则信息")
    @GetMapping(value = GET_FEE_RULE_LIST)
    @InnerAuth
    public R<List<FeeRule>> getFeeRuleList(@RequestParam("feeRuleIds") String feeRuleIds) {
        List<FeeRule> feeRules = feeRuleService.listByIds(List.of(feeRuleIds.split(",")));
        return R.ok(feeRules);
    }

    @Operation(summary = "获取费用规则详细信息")
    @GetMapping(value = GET_FEE_RULE)
    public R<FeeRule> getFeeRule(@PathVariable("id") Long id)
    {
        return R.ok(feeRuleService.getById(id));
    }

    @Override
    @PostMapping(value = GET_FEE_RULE_AMOUNT)
    public R<FeeRuleResponse> getFeeRuleAmount(FeeRuleRequest feeRuleRequest) {
        return R.ok(feeRuleService.getFeeRule(feeRuleRequest));
    }
}
