package com.share.user.service.impl;

import java.util.List;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.share.common.core.exception.ServiceException;
import com.share.common.data.service.impl.BaseServiceImpl;
import com.share.common.security.utils.SecurityUtils;
import com.share.user.service.IUserInfoService;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.share.user.mapper.UserInfoMapper;
import com.share.user.api.domain.UserInfo;

/**
 * 用户Service业务层处理
 *
 * @author xxx
 * @date 2025-09-03
 */
@Service
@Slf4j
public class UserInfoServiceImpl extends BaseServiceImpl<UserInfoMapper, UserInfo> implements IUserInfoService {
    @Autowired
    private WxMaService wxMaService;

    /**
     * 查询用户列表
     *
     * @param userInfo 用户
     * @return 用户
     */
    @Override
    public List<UserInfo> selectUserInfoList(UserInfo userInfo) {
        return baseMapper.selectUserInfoList(userInfo);
    }

    @Override
    public UserInfo wxLogin(String code) {
        String openid = null;
        //请求获得该微信用户openid
        try {
            WxMaJscode2SessionResult sessionInfo = wxMaService.getUserService().getSessionInfo(code);
            openid = sessionInfo.getOpenid();
            log.info("【小程序授权】openId={}", openid);
        } catch (WxErrorException e) {
            e.printStackTrace();
            throw new ServiceException("微信登录失败");
        }
        UserInfo userInfo = getOne(new LambdaQueryWrapper<UserInfo>().eq(UserInfo::getWxOpenId, openid));
        if (userInfo == null) {
            userInfo = new UserInfo();
            userInfo.setNickname(String.valueOf(System.currentTimeMillis()));
            userInfo.setAvatarUrl("https://oss.aliyuncs.com/aliyun_id_photo_bucket/default_handsome.jpg");
            userInfo.setWxOpenId(openid);
            this.save(userInfo);
        }
        return userInfo;
    }

    @Override
    public UserInfo isFreeDeposit(Long id) {
        if (id == null ){
            id = SecurityUtils.getUserId();
        }
        UserInfo userInfo = getById(id);
        userInfo.setDepositStatus("1");
        return userInfo;
    }

}
