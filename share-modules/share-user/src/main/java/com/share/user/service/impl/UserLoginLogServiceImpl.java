package com.share.user.service.impl;

import java.util.List;

import com.share.common.data.service.impl.BaseServiceImpl;
import com.share.user.service.IUserLoginLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.share.user.mapper.UserLoginLogMapper;
import com.share.user.api.domain.UserLoginLog;

/**
 * 用户登录记录Service业务层处理
 *
 * @author xxx
 * @date 2025-09-03
 */
@Service
public class UserLoginLogServiceImpl extends BaseServiceImpl<UserLoginLogMapper, UserLoginLog> implements IUserLoginLogService
{
    @Autowired
    private UserLoginLogMapper userLoginLogMapper;

    /**
     * 查询用户登录记录列表
     *
     * @param userLoginLog 用户登录记录
     * @return 用户登录记录
     */
    @Override
    public List<UserLoginLog> selectUserLoginLogList(UserLoginLog userLoginLog)
    {
        return userLoginLogMapper.selectUserLoginLogList(userLoginLog);
    }

}
