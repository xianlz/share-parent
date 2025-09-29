package com.share.order.service.impl;

import java.util.List;

import com.share.common.data.service.impl.BaseServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.share.order.mapper.OrderBillMapper;
import com.share.api.domain.OrderBill;
import com.share.order.service.IOrderBillService;

/**
 * 订单账单Service业务层处理
 *
 * @author xxx
 * @date 2025-09-17
 */
@Service
public class OrderBillServiceImpl extends BaseServiceImpl<OrderBillMapper, OrderBill> implements IOrderBillService
{
    @Autowired
    private OrderBillMapper orderBillMapper;

    /**
     * 查询订单账单列表
     *
     * @param orderBill 订单账单
     * @return 订单账单
     */
    @Override
    public List<OrderBill> selectOrderBillList(OrderBill orderBill)
    {
        return orderBillMapper.selectOrderBillList(orderBill);
    }

}
