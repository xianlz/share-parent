package com.share.device.repository;

import com.share.device.domain.StationLocation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StationLocationRepository extends MongoRepository<StationLocation, String> {

    /**
     * 解析：getBy + StationId
     * 等价于：findByStationId(Long stationId)
     * 生成的查询：{ "stationId": ?0 }
     * 返回类型：StationLocation（单个实体）
     * @param stationId
     * @return
     */
    StationLocation getByStationId(Long stationId);

    /**
     * deleteByStationId(Long stationId)
     * 解析：deleteBy + StationId
     * 生成的查询：{ "stationId": ?0 }
     * 行为：删除所有匹配的文档
     * @param stationId
     */
    void deleteByStationId(Long stationId);
}
