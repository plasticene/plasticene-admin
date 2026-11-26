package com.plasticene.admin;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * @author ZFJ
 */
@SpringBootApplication
@MapperScan(basePackages = {"com.plasticene.admin.system.**.dao", "com.plasticene.admin.flow.demo.purchase.dao"})
public class PlasticeneAdminApplication {

    public static void main(String[] args) {
        SpringApplication.run(PlasticeneAdminApplication.class, args);
    }

}
