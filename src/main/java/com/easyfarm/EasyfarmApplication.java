package com.easyfarm;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class EasyfarmApplication {

    public static void main(String[] args) {
        SpringApplication.run(EasyfarmApplication.class, args);

        System.out.println("Swagger UI：http://localhost:8080/swagger-ui/index.html");
        System.out.println("Knife4j UI：http://localhost:8080/doc.html");
    }

}
