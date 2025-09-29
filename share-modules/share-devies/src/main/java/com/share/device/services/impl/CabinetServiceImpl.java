package com.share.device.services.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.share.common.data.service.impl.BaseServiceImpl;
import com.share.device.domain.Cabinet;
import com.share.device.mapper.CabinetMapper;
import com.share.device.services.ICabinetService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class CabinetServiceImpl extends BaseServiceImpl<CabinetMapper, Cabinet> implements ICabinetService {


    @Override
    public List<Cabinet> list(Cabinet cabinet) {
        return baseMapper.selectCabinetList(cabinet);
    }

    @Override
    public List<Cabinet> searchNoUseList(String keyword) {
        LambdaQueryWrapper<Cabinet> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cabinet::getStatus, "0");
        if (keyword != null && !"".equals(keyword)) {
            wrapper.like(Cabinet::getCabinetNo, keyword);
        }
        return baseMapper.selectList(wrapper);
    }

    @Override
    public Cabinet getCabinetByNo(String cabinetNo) {
        return this.getOne(new LambdaQueryWrapper<Cabinet>().eq(Cabinet::getCabinetNo,cabinetNo));
    }
}
