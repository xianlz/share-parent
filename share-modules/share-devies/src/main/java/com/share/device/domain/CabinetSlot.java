package com.share.device.domain;

import com.share.common.core.web.domain.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "充电宝插槽")
public class CabinetSlot extends BaseEntity {

    @Schema(description = "柜机id")
    private Long cabinetId;
    @Schema(description = "插槽编号")
    private String slotNo;
    @Schema(description = "充电宝id")
    private Long powerBankId;
    @Schema(description = "状态（1：占用 0：空闲 2：锁定）")
    private String status;


}
