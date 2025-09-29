package com.share.device.services.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.share.common.core.exception.ServiceException;
import com.share.common.data.service.impl.BaseServiceImpl;
import com.share.device.domain.PowerBank;
import com.share.device.mapper.PowerBankMapper;
import com.share.device.services.IPowerBankService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class PowerBankServiceImpl extends BaseServiceImpl<PowerBankMapper, PowerBank> implements IPowerBankService {

    @Override
    public List<PowerBank> selectPowerBankList(PowerBank powerBank) {
        return baseMapper.selectPowerBankList(powerBank);
    }

    @Override
    public boolean savePowerBank(PowerBank powerBank) {
        long count = count(new LambdaQueryWrapper<PowerBank>().eq(PowerBank::getPowerBankNo, powerBank.getPowerBankNo()));
        if (count > 0) {
            throw new ServiceException("该编号已存在，无法保存");
        }
        return save(powerBank);
    }

    @Override
    public int updatePowerBank(PowerBank powerBank) {
        PowerBank existsPowerBank = getById(powerBank.getId());
        if (existsPowerBank == null || !"0".equals(existsPowerBank.getStatus())) {
            throw new ServiceException("该充电宝非未投放状态，无法修改");
        }
        boolean b = updateById(powerBank);
        return b ? 1 : 0;
    }


}
