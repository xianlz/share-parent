package com.share.device.services.impl;

import com.share.common.data.service.impl.BaseServiceImpl;
import com.share.device.domain.CabinetType;
import com.share.device.mapper.CabinetTypeMapper;
import com.share.device.services.ICabinetTypeService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class CabinetTypeServiceImpl extends BaseServiceImpl<CabinetTypeMapper , CabinetType> implements ICabinetTypeService {


    @Override
    public List<CabinetType> listByCabinetType(CabinetType cabinetType) {
        return baseMapper.listByCreateByList(cabinetType);
    }
}
