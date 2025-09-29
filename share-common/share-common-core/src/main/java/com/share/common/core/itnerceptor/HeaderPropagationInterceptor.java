package com.share.common.core.itnerceptor;

import com.share.common.core.constant.SecurityConstants;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Enumeration;
import java.util.Iterator;

@Component
@Slf4j
public class HeaderPropagationInterceptor implements RequestInterceptor {

    @Value("${spring.application.name:unknown}")
    private String serviceName;

    @Override
    public void apply(RequestTemplate template) {
        // 首先设置内部请求标识
        template.header(SecurityConstants.FROM_SOURCE, SecurityConstants.INNER);
        template.header("X-Service-Name", serviceName);
        //然后复制当前请求的特定头信息
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        if (requestAttributes instanceof ServletRequestAttributes) {
            HttpServletRequest request = ((ServletRequestAttributes) requestAttributes).getRequest();
            // 复制需要传递的头信息
            Enumeration<String> headerNames = request.getHeaderNames();
            Iterator<String> iterator = headerNames.asIterator();
            while (iterator.hasNext()) {
                String name = iterator.next();
                String value = request.getHeader(name);
                template.header(name, value);
            }
        }
    }

    private void copyHeaderIfPresent(HttpServletRequest request, RequestTemplate template, String headerName) {
        String headerValue = request.getHeader(headerName);
        if (headerValue != null && !headerValue.trim().isEmpty()) {
            template.header(headerName, headerValue);
        }
    }

}
