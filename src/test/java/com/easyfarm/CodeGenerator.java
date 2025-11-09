package com.easyfarm;

import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.config.OutputFile;
import com.baomidou.mybatisplus.generator.engine.FreemarkerTemplateEngine;

import java.nio.file.Paths;
import java.util.Collections;

public class CodeGenerator {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/easyfarm";
        String username = "root";
        String password = "123456";
//        String moduleName = "sys";
        String mapperLocation = "D:\\04_Workspace\\Data\\DevTools\\IDEA\\JavaWeb\\easyfarm\\src\\main\\resources\\mapper";
        String tables = "user,role,consumer,farmer,admin,shop,product_category,product,shopping_cart,shipping_address,orders,order_detail,shop_data,content_operation,product_data";
        FastAutoGenerator.create(url, username, password)
                .globalConfig(builder -> builder
                        .author("luplume")
                        .outputDir(Paths.get(System.getProperty("user.dir")) + "/src/main/java")
                        .commentDate("yyyy-MM-dd")
                )
                .packageConfig(builder -> builder
                        .parent("com.easyfarm")
                        .entity("entity")
                        .mapper("mapper")
                        .service("service")
                        .serviceImpl("service.impl")
                        .xml("mapper.xml")
//                        .moduleName(moduleName)
                        .pathInfo(Collections.singletonMap(OutputFile.xml, mapperLocation)) //mapper.xml生成路径
                )
                .strategyConfig(builder -> builder
                        .addInclude(tables) //需要生成的表名
                        .entityBuilder()
                        .enableLombok()
                )
                .templateEngine(new FreemarkerTemplateEngine())
                .execute();
    }
}
