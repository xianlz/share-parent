package com.share.auth.service;

import com.share.common.core.constant.Constants;
import com.share.common.core.domain.R;
import com.share.common.core.exception.ServiceException;
import com.share.system.api.model.LoginUser;
import com.share.user.api.domain.UserInfo;
import com.share.user.api.feign.IUserFeign;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class H5LoginService {
    private final IUserFeign userFeign;

    private SysRecordLogService recordLogService;

    public LoginUser login(String code) {
        if (code == null || code.equals("")) {
            throw new ServiceException("微信code必须填写");
        }
        R<UserInfo> userInfoR = userFeign.wxLogin(code);
        if (userInfoR == null || userInfoR.getData() == null) {
            throw new ServiceException("微信授权登录失败");
        }
        if (R.FAIL == userInfoR.getCode()) {
            throw new ServiceException(userInfoR.getMsg());
        }
        UserInfo userInfo = userInfoR.getData();
        LoginUser loginUser = new LoginUser();
        loginUser.setUserid(userInfo.getId());
        loginUser.setUsername(userInfo.getWxOpenId());
        loginUser.setStatus(userInfo.getStatus() + "");
        if ("0".equals(userInfo.getStatus())) {
            recordLogService.recordLogininfor(userInfo.getWxOpenId(), Constants.LOGIN_FAIL, "用户已停用，请联系管理员");
            throw new ServiceException("对不起，您的账号：" + userInfo.getWxOpenId() + " 已停用");
        }
        return loginUser;
    }
}
