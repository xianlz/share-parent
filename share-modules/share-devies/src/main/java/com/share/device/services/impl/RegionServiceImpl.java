package com.share.device.services.impl;

import com.alibaba.nacos.client.naming.utils.CollectionUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.share.common.data.service.impl.BaseServiceImpl;
import com.share.device.domain.Region;
import com.share.device.mapper.RegionMapper;
import com.share.device.services.IRegionService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class RegionServiceImpl extends BaseServiceImpl<RegionMapper, Region> implements IRegionService {
    @Override
    public List<Region> treeSelect(String parentCode) {
        if (null == parentCode || "".equals(parentCode)){
            treeList();
        }
        List<Region> list = list(new LambdaQueryWrapper<Region>().eq(Region::getParentCode , parentCode));
        if (!CollectionUtils.isEmpty(list)) {
            list.forEach(item -> {
                long count = count(new LambdaQueryWrapper<Region>().eq(Region::getParentCode, item.getCode()));
                if (count > 0) {
                    item.setHasChildren(true);
                } else {
                    item.setHasChildren(false);
                }
            });
        }
        return list;
    }

    @Override
    public List<Region> treeList() {
        List<Region> list = list();
        return Region.buildTree(list);
    }

    @Override
    public Region getByCode(String code) {
        return getOne(new LambdaQueryWrapper<Region>().eq(Region::getCode , code));
    }
}
