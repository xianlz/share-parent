package com.share.user.api.feign;


import com.share.common.core.constant.ServiceNameConstants;
import com.share.common.core.domain.R;
import com.share.user.api.domain.UserInfo;
import com.share.user.api.fallback.UserFeignFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@FeignClient(
        value = ServiceNameConstants.USER_SERVICE,
        contextId = "userFeign",
        fallbackFactory = UserFeignFallbackFactory.class
)
public interface IUserFeign {

    String API_PREFIX = "/user-api";

    String WX_LOGIN = API_PREFIX + "/wxLogin/{code}";

    String CURRENT_USER_INFO = API_PREFIX + "/current-user-info";


    String GET_USER_BY_ID = API_PREFIX + "get-by-id/{id}";

    /**
     * 小程序登录
     * @param code
     * @return
     */
    @PostMapping(WX_LOGIN)
    R<UserInfo> wxLogin(@PathVariable("code") String code);


    /**
     * 获取当前用户信息
     * @return
     */
    @GetMapping(CURRENT_USER_INFO)
    R<UserInfo> currentUserInfo();


    /**
     * 根据id获取用户
     * @param id
     * @return
     */
    @GetMapping(GET_USER_BY_ID)
    R<UserInfo> getById(@PathVariable("id") Long id);
}
