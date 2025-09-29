package com.share.device.services.impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.share.common.data.service.impl.BaseServiceImpl;
import com.share.device.domain.CabinetSlot;
import com.share.device.mapper.CabinetSlotMapper;
import com.share.device.services.ICabinetSlotService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class CabinetSlotServiceImpl extends BaseServiceImpl<CabinetSlotMapper,CabinetSlot> implements ICabinetSlotService {

    @Override
    public List<CabinetSlot> getCabinetSlotByCabinetId(Long cabinetId) {
        return this.list(new LambdaQueryWrapper<CabinetSlot>().eq(CabinetSlot::getCabinetId , cabinetId));
    }
}
