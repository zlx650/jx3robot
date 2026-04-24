package cn.weirdsky.jx3.jjcbot;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@ComponentScan(basePackages = {"jx3api.api","cn.weirdsky.jx3.jjcbot"})
@SpringBootApplication
@MapperScan(basePackages = {"cn.weirdsky.jx3.jjcbot.mapper"})
@EnableScheduling
//@EnableJX3Api
public class JX3JJCBotApplication {

    public static void main(String[] args) {
        SpringApplication.run(JX3JJCBotApplication.class, args);
    }

}
