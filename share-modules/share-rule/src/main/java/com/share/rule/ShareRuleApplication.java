package com.share.rule;


import com.share.common.security.annotation.EnableCustomConfig;
import com.share.common.security.annotation.EnableRyFeignClients;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@EnableCustomConfig
@EnableRyFeignClients(basePackages = {"com.share.**.api.feign" , "com.share.**.api"} )
@SpringBootApplication
@MapperScan("com.share.**.mapper")
public class ShareRuleApplication {
    public static void main(String[] args)
    {
        SpringApplication.run(ShareRuleApplication.class, args);
        System.out.println("(♥◠‿◠)ﾉﾞ  规则服务模块启动成功   ლ(´ڡ`ლ)ﾞ  \n" +
                " |(_ o _) /        _( )_ .'         \n" +
                " .-------.       ____     __        \n" +
                " |  _ _   \\      \\   \\   /  /    \n" +
                " | ( ' )  |       \\  _. /  '       \n" +
                " | (_,_).' __  ___(_ o _)'          \n" +
                " |  |\\ \\  |  ||   |(_,_)'         \n" +
                " |  | \\ `'   /|   `-'  /           \n" +
                " |  |  \\    /  \\      /           \n" +
                " ''-'   `'-'    `-..-'              ");
    }
}
