package com.share.user.feign;


import com.share.common.core.domain.R;
import com.share.common.security.annotation.InnerAuth;
import com.share.user.api.domain.UserInfo;
import com.share.user.api.feign.IUserFeign;
import com.share.user.service.IUserInfoService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@AllArgsConstructor
public class UserFeignClient implements IUserFeign {

    private final IUserInfoService userInfoService;

    @Operation(summary = "小程序授权登录")
    @InnerAuth
    @PostMapping(WX_LOGIN)
    @Override
    public R<UserInfo> wxLogin(@PathVariable("code") String code) {
        return R.ok(userInfoService.wxLogin(code));
    }

    @Override
    @GetMapping(CURRENT_USER_INFO)
    public R<UserInfo> currentUserInfo() {
        return R.ok(userInfoService.isFreeDeposit(null));
    }

    @Override
    @GetMapping(GET_USER_BY_ID)
    public R<UserInfo> getById(Long id) {
        return R.ok(userInfoService.isFreeDeposit(id));
    }

}
