package com.share.device.controller;

import com.share.device.services.ICabinetSlotService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/cabinetSlot")
@AllArgsConstructor

@Tag(name = "充电宝插槽接口管理")
public class CabinetSlotController {

    private final ICabinetSlotService cabinetSlotService;


}
