package com.share.device.services;

import com.baomidou.mybatisplus.extension.service.IService;
import com.share.device.domain.PowerBank;

import java.util.List;

public interface IPowerBankService extends IService<PowerBank> {
    List<PowerBank> selectPowerBankList(PowerBank powerBank);

    boolean savePowerBank(PowerBank powerBank);

    int updatePowerBank(PowerBank powerBank);
}
