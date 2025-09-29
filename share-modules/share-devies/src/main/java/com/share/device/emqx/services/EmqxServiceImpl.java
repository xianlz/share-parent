package com.share.device.emqx.services;

import com.share.device.emqx.config.EmqxProperties;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class EmqxServiceImpl {
    private final EmqxProperties emqxProperties;

//    public AuthVo auth(AuthDto authDto) {
//        //排除系统客户端
//        if (authDto.getClientid().equals(emqxProperties.getClientId())) {
//            return AuthVo.builder()
//                    .result(ALLOW)
//                    .build();
//        }
//    }

}
