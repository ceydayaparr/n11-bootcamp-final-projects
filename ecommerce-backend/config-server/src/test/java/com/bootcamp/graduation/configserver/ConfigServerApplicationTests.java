package com.bootcamp.graduation.configserver;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "eureka.client.enabled=false",
        "spring.cloud.config.server.bootstrap=false"
})
class ConfigServerApplicationTests {

    @Test
    void contextLoads() {
    }
}
