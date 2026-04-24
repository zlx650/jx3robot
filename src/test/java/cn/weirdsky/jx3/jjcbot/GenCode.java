package cn.weirdsky.jx3.jjcbot;


import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.engine.FreemarkerTemplateEngine;
import org.junit.jupiter.api.Disabled;

import java.nio.file.Paths;

@Disabled
public class GenCode {
    public static void main(String[] args) {
        String url = "jdbc:mysql://121.199.8.97:3402/jx3-jjcbot?useSSL=false&serverTimezone=Asia/Shanghai&useUnicode=true&characterEncoding=UTF-8&allowPublicKeyRetrieval=true";
        FastAutoGenerator.create(url, "root", "1111")
                .globalConfig(builder -> builder
                        .author("zhut")
                        .outputDir("E:\\gen\\")
                )
                .packageConfig(builder -> builder
                        .parent("cn.weirdsky.jx3.jjcbot")
                        .entity("pojo")
                        .mapper("mapper")
                        .service("service")
                        .serviceImpl("service.impl")
                        .xml("mapper.xml")
                )
                .strategyConfig(builder -> builder
                        .addInclude("t_commands", "sys_role_perm", "sys_user_role", "sys_permission", "sys_role", "sys_user")
                        .addTablePrefix("t_")
                        .controllerBuilder().enableRestStyle().build()
                )
                .templateEngine(new FreemarkerTemplateEngine())
                .execute();
    }
}
