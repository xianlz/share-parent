package com.share.auth.controller;

import com.share.auth.service.H5LoginService;
import com.share.common.core.domain.R;
import com.share.common.security.service.TokenService;
import com.share.system.api.model.LoginUser;
import io.swagger.v3.oas.annotations.Operation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
public class H5TokenController {

    private final H5LoginService h5LoginService;
    private final TokenService tokenService;

    @Operation(summary = "微信登录")
    @GetMapping("/h5/login/{code}")
    public R login(@PathVariable String code) {
        // 用户登录
        LoginUser userInfo = h5LoginService.login(code);
        // 获取登录token
        return R.ok(tokenService.createToken(userInfo));
    }


}
