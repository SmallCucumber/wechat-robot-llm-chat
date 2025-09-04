package cn.netintech.robot;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
@Slf4j
@EnableAsync
public class WechatRobotChatApplication
{
    public static void main(String[] args) {
        SpringApplication.run(WechatRobotChatApplication.class, args);
        log.info("微信企业机器人服务启动成功");
    }
}
