package com.share.user.config;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.impl.WxMaServiceImpl;
import cn.binarywang.wx.miniapp.config.impl.WxMaDefaultConfigImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class WxMaConfig {


    @Bean
    public WxMaService getWxMaService(WxMaProperties wxMaProperties){
        WxMaDefaultConfigImpl defaultConfig = new WxMaDefaultConfigImpl();
        defaultConfig.setAppid(wxMaProperties.getAppId());
        defaultConfig.setSecret(wxMaProperties.getSecret());
        WxMaService service = new WxMaServiceImpl();
        service.setWxMaConfig(defaultConfig);
        return service;
    }

}
