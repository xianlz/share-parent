package com.share.user.api;

import com.share.common.core.web.controller.BaseController;
import com.share.user.service.IUserInfoService;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
@Schema(name = "用户信息")
@RequestMapping("/user-api")
public class UserApiController extends BaseController {

    private final IUserInfoService userInfoService;



}
