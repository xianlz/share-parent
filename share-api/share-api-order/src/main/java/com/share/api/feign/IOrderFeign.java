package com.share.api.feign;

import com.share.api.domain.OrderInfo;
import com.share.common.core.constant.ServiceNameConstants;
import com.share.common.core.domain.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(contextId = "IOrderFeign",
        name = ServiceNameConstants.ORDER_SERVICE,
        fallbackFactory = OrderFeignFallback.class)
public interface IOrderFeign {

    String API_PREFIX = "/userInfo";

    String GET_NO_FINISH_ORDER_BY_USER_ID =API_PREFIX +  "/getNoFinishOrder/{userId}";

    @GetMapping(GET_NO_FINISH_ORDER_BY_USER_ID)
    R<OrderInfo> getNoFinishOrder(@PathVariable("userId") Long userId);

}


