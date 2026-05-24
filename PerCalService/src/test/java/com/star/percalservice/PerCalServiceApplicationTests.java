package com.star.percalservice;

import com.star.percalservice.utils.AesPasswordUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class PerCalServiceApplicationTests {

    @Autowired
    private AesPasswordUtils aesPasswordUtils;

    @Test
    void contextLoads() throws Exception {
        System.out.println(aesPasswordUtils.encryptPassword("123456"));
    }

}
