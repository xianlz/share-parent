package com.share.api.feign;

import com.share.api.domain.OrderInfo;
import com.share.common.core.domain.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class OrderFeignFallback implements FallbackFactory<IOrderFeign> {
    @Override
    public IOrderFeign create(Throwable cause) {
        return userId -> {
            log.error("调用feign接口失败，失败原因："+cause.getMessage());
            return R.fail("远程调用失败！");
        };
    }
}
