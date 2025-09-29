package com.share.device.controller;

import com.share.common.core.web.controller.BaseController;
import com.share.common.core.web.domain.AjaxResult;
import com.share.common.core.web.page.TableDataInfo;
import com.share.common.security.annotation.RequiresPermissions;
import com.share.device.domain.CabinetType;
import com.share.device.services.ICabinetTypeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@AllArgsConstructor
@RestController
@RequestMapping("/cabinetType")
@Tag(name = "柜机类型接口管理")
public class CabinetTypeController extends BaseController {

    private final ICabinetTypeService cabinetTypeService;

    @GetMapping("/list")
    @Operation(summary = "分页查询")
    public TableDataInfo listPage(CabinetType cabinetType){
        startPage();
        List<CabinetType> cabinetTypeList = cabinetTypeService.listByCabinetType(cabinetType);
        return getDataTable(cabinetTypeList);
    }
    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public AjaxResult detail(@PathVariable("id") Long id ){
        CabinetType cabinetType = cabinetTypeService.getById(id);
        return success(cabinetType);
    }

    @PostMapping
    @Operation(summary = "新增")
    public AjaxResult save(@RequestBody @Validated CabinetType cabinetType){
        boolean isSuccess = cabinetTypeService.save(cabinetType);
        return toAjax(isSuccess);
    }
    @PutMapping
    @Operation(summary = "修改")
    public AjaxResult update(@RequestBody @Validated CabinetType cabinetType){
        boolean isSuccess = cabinetTypeService.updateById(cabinetType);
        return toAjax(isSuccess);
    }

    @DeleteMapping("/{ids}")
    @Operation(summary = "删除")
    @RequiresPermissions("device:cabinetType:remove")
    public AjaxResult delete(@PathVariable("ids") String ids){
        boolean isSuccess = cabinetTypeService.removeBatchByIds(List.of(ids.split(",")));
        return toAjax(isSuccess);
    }


}
