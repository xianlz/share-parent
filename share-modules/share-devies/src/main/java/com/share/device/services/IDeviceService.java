package com.share.device.services;

import com.share.device.vo.ScanChargeVo;
import com.share.device.vo.StationVo;

import java.util.List;

public interface IDeviceService {
    List<StationVo> nearbyStation(String latitude, String longitude, Integer searchPcRadius);

    StationVo getStation(Long id, String latitude, String longitude);

    /**
     * 扫码充电
     * @param cabinetNo
     * @return
     */
    ScanChargeVo scanCharge(String cabinetNo);
}
