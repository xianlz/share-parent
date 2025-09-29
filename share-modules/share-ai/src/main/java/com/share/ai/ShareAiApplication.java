package com.share.ai;

import com.share.common.security.annotation.EnableCustomConfig;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@EnableCustomConfig
@EnableFeignClients
@SpringBootApplication
//@MapperScan("com.share.**.mapper")
public class ShareAiApplication {
}
