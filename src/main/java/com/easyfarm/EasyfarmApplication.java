package com.easyfarm;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class EasyfarmApplication {

    public static void main(String[] args) {
        SpringApplication.run(EasyfarmApplication.class, args);

        // ANSI转义码：重置所有样式
        String RESET = "\033[0m";
        // 绿色文本
        String GREEN = "\033[32m";

        System.out.println(GREEN + " ➜ " + RESET +  "SwaggerUI: " + "http://localhost:8080/swagger-ui/index.html");
        System.out.println(GREEN + " ➜ " + RESET +  "Knife4jUI: " + "http://localhost:8080/doc.html");
    }

}
