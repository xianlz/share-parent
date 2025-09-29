package com.share.user.api.fallback;

import com.share.common.core.domain.R;
import com.share.user.api.domain.UserInfo;
import com.share.user.api.feign.IUserFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class UserFeignFallbackFactory implements FallbackFactory<IUserFeign> {
    @Override
    public IUserFeign create(Throwable cause) {
        return new IUserFeign() {
            @Override
            public R<UserInfo> wxLogin(String code) {
                log.error("调用微信登录feign接口失败，失败原因："+cause.getMessage());
                return R.fail("远程调用失败！");
            }

            @Override
            public R<UserInfo> currentUserInfo() {
                log.error("调用获取当前用户信息feign接口失败，失败原因："+cause.getMessage());
                return R.fail("远程调用失败！");
            }

            @Override
            public R<UserInfo> getById(Long id) {
                log.error("调用获取指定用户信息feign接口失败，失败原因："+cause.getMessage());
                return R.fail("远程调用失败！");
            }
        };
    }
}
