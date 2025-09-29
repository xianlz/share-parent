package com.share.device.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.share.device.domain.CabinetType;
import org.apache.ibatis.annotations.Param;

import java.util.List;


public interface CabinetTypeMapper extends BaseMapper<CabinetType> {

    List<CabinetType> listByCreateByList(@Param("cabinetType") CabinetType cabinetType);

}
