package com.share.device.services;

import com.baomidou.mybatisplus.extension.service.IService;
import com.share.device.domain.CabinetSlot;

import java.util.List;

public interface ICabinetSlotService extends IService<CabinetSlot> {

    List<CabinetSlot> getCabinetSlotByCabinetId(Long cabinetId);

}
