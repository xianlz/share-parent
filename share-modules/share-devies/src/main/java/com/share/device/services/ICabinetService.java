package com.share.device.services;

import com.baomidou.mybatisplus.extension.service.IService;
import com.share.device.domain.Cabinet;

import java.util.List;

public interface ICabinetService extends IService<Cabinet> {
    List<Cabinet> list(Cabinet cabinet);

    List<Cabinet> searchNoUseList(String keyword);

    Cabinet getCabinetByNo(String cabinetNo);
}
