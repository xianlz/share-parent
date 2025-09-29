package com.share.order.service;

import java.util.List;
import com.share.api.domain.OrderInfo;
import com.baomidou.mybatisplus.extension.service.IService;
import com.share.api.vo.EndOrderVo;
import com.share.api.vo.SubmitOrderVo;

/**
 * 订单Service接口
 *
 * @author xxx
 * @date 2025-09-17
 */
public interface IOrderInfoService extends IService<OrderInfo>
{

    /**
     * 查询订单列表
     *
     * @param orderInfo 订单
     * @return 订单集合
     */
    public List<OrderInfo> selectOrderInfoList(OrderInfo orderInfo);

    OrderInfo getNoFinishOrder(Long userId);

    OrderInfo selectOrderInfoById(Long id);

    Long submitOrder(SubmitOrderVo submitOrderVo);

    void endOrder(EndOrderVo endOrderVo);

    List<OrderInfo> pageListByUserId(Long userId);

    OrderInfo orderInfo(Long id);
}
