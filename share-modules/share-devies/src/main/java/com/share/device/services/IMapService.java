package com.share.device.services;

public interface IMapService {

    /**
     * 计算两点之间的距离
     * @param startLongitude
     * @param startLatitude
     * @param endLongitude
     * @param endLatitude
     * @return
     */
    Double calculateDistance(String startLongitude , String startLatitude , String endLongitude , String endLatitude);

}
