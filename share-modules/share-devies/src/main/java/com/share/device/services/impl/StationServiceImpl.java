package com.share.device.services.impl;


import com.alibaba.nacos.client.naming.utils.CollectionUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.share.common.data.service.impl.BaseServiceImpl;
import com.share.device.domain.Cabinet;
import com.share.device.domain.Region;
import com.share.device.domain.Station;
import com.share.device.domain.StationLocation;
import com.share.device.mapper.StationMapper;
import com.share.device.repository.StationLocationRepository;
import com.share.device.services.ICabinetService;
import com.share.device.services.IRegionService;
import com.share.device.services.IStationService;
import lombok.AllArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@AllArgsConstructor
@Service
public class StationServiceImpl extends BaseServiceImpl<StationMapper, Station> implements IStationService {

    private final IRegionService regionService;
    private final ICabinetService cabinetService;
    private final StationLocationRepository stationLocationRepository;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int saveStation(Station station) {
        buildFullAddress(station);
        boolean save = save(station);
        if (save) {
            StationLocation stationLocation = new StationLocation();
            stationLocation.setId(ObjectId.get().toString());
            stationLocation.setStationId(station.getId());
            stationLocation.setLocation(new GeoJsonPoint(station.getLongitude().doubleValue(), station.getLatitude().doubleValue()));
            stationLocation.setCreateTime(new Date());
            stationLocationRepository.save(stationLocation);
        }
        return save ? 1 : 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateStation(Station station) {
        buildFullAddress(station);
        Long id = station.getId();
        StationLocation stationLocation = stationLocationRepository.getByStationId(id);
        stationLocation.setLocation(new GeoJsonPoint(station.getLongitude().doubleValue(), station.getLatitude().doubleValue()));
        stationLocationRepository.save(stationLocation);
        return baseMapper.updateById(station);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int setData(Station station) {
        this.updateById(station);

        //更正柜机使用状态
        Cabinet cabinet = cabinetService.getById(station.getCabinetId());
        cabinet.setStatus("1");
        cabinetService.updateById(cabinet);
        return 1;
    }

    private void buildFullAddress(Station station) {
        Region province = regionService.getByCode(station.getProvinceCode());
        Region city = regionService.getByCode(station.getCityCode());
        Region district = regionService.getByCode(station.getDistrictCode());
        station.setFullAddress(province.getName() + StringPool.DASH + city.getName() + StringPool.DASH + district.getName() + StringPool.DASH + station.getAddress());
    }

    @Override
    public List<Station> selectStationList(Station station) {
        List<Station> list = baseMapper.selectStationList(station);
        List<Long> cabinetIdList = list.stream().map(Station::getCabinetId).collect(Collectors.toList());
        Map<Long, String> cabinetIdToCabinetNoMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(cabinetIdList)) {
            List<Cabinet> cabinetList = cabinetService.list(new LambdaQueryWrapper<Cabinet>().in(Cabinet::getId, cabinetIdList));
            cabinetIdToCabinetNoMap = cabinetList.stream().collect(Collectors.toMap(Cabinet::getId, Cabinet::getCabinetNo));
        }
        for (Station item : list) {
            item.setCabinetNo(cabinetIdToCabinetNoMap.get(item.getCabinetId()));
        }
        return list;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeBatchByIds(Collection<?> list) {
        for (Object id : list) {
            stationLocationRepository.deleteByStationId(Long.parseLong(id.toString()));
        }
        return super.removeBatchByIds(list);
    }
}
