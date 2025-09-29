package com.share.device.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.share.common.core.web.domain.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Data
@Schema(description = "地区信息")
public class Region extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 地区编码
     */
    @Schema(description = "地区编码")
    private String code;

    /**
     * 上级地区code
     */
    @Schema(description = "上级地区code")
    private String parentCode;

    /**
     * 地区名称
     */
    @Schema(description = "地区名称")
    private String name;

    /**
     * 地区级别
     */
    @Schema(description = "地区级别")
    private Long level;

    /**
     * 是否有子节点
     */
    @TableField(exist = false)
    private Boolean hasChildren;

    /**
     * 子节点
     */
    @TableField(exist = false)
    private List<Region> children;

    public static List<Region> buildTree(List<Region> regionList) {
        Map<String, List<Region>> groupByParentCode = regionList.stream().filter(region -> region.getParentCode() != null).collect(Collectors.groupingBy(Region::getParentCode));
        List<Region> province = regionList.stream().filter(Region -> Region.getLevel().equals(1l)).toList().stream().collect(Collectors.toList());
        for (Region region : province) {
            findChildren(region , groupByParentCode);
        }
        return province;
    }

    private static void findChildren(Region region, Map<String, List<Region>> groupByParentCode) {
        if (region.getLevel().equals(3l)) {
            return;
        }
        List<Region> children = groupByParentCode.get(region.getCode());
        region.setChildren(children);
        for (Region child : children) {
            findChildren(child, groupByParentCode);
        }
    }
}