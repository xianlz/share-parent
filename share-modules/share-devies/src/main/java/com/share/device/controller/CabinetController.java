package com.share.device.controller;

import com.share.common.core.web.controller.BaseController;
import com.share.common.core.web.domain.AjaxResult;
import com.share.common.core.web.page.TableDataInfo;
import com.share.device.domain.Cabinet;
import com.share.device.services.ICabinetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;

@AllArgsConstructor
@RestController
@RequestMapping("/cabinet")
@Tag(name = "充电宝柜机接口管理")
public class CabinetController extends BaseController {

    private final ICabinetService cabinetService;

    @GetMapping("/list")
    @Operation(summary = "分页列表")
    public TableDataInfo list(Cabinet cabinet){
        startPage();
        return getDataTable(cabinetService.list(cabinet));
    }

    @GetMapping("/{id}")
    @Operation(summary = "详情")
    public AjaxResult detail(@PathVariable("id") Long id ){
        return success(cabinetService.getById(id));
    }

    @PostMapping
    @Operation(summary = "新增")
    public AjaxResult save(@RequestBody Cabinet cabinet){
        return toAjax(cabinetService.save(cabinet));
    }
    @PutMapping
    @Operation(summary = "修改")
    public AjaxResult update(@RequestBody Cabinet cabinet){
        return toAjax(cabinetService.updateById(cabinet));
    }

    @DeleteMapping("/{ids}")
    @Operation(summary = "删除")
    public AjaxResult delete(@PathVariable("ids") Long[] ids){
        return toAjax(cabinetService.removeByIds(Arrays.asList(ids)));
    }

    @GetMapping("/searchNoUseList/{keyword}")
    @Operation(summary = "搜索未使用柜机")
    public AjaxResult searchNoUseList(@PathVariable("keyword") String keyword){
        return success(cabinetService.searchNoUseList(keyword));
    }

    @GetMapping("/getCabinet/{cabinetNo}")
    @Operation(summary = "搜索未使用柜机")
    public AjaxResult getCabinetByNo(@PathVariable("cabinetNo") String cabinetNo){
        return success(cabinetService.getCabinetByNo(cabinetNo));
    }

}
