package com.share.rule.domain;

import com.share.common.core.web.domain.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "用户")
public class FeeRule extends BaseEntity {
    
    @Schema(description = "规则名称")
    private String name;

    @Schema(description = "规则代码")
    private String rule;

    @Schema(description = "规则描述")
    private String description;

    @Schema(description = "状态代码，1有效，2关闭")
    private String status;

}
