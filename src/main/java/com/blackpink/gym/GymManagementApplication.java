package com.blackpink.gym;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.BeanCreationException;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.blackpink.gym.mapper")
//public class GymManagementApplication {
//
//    public static void main(String[] args) {
//        SpringApplication.run(GymManagementApplication.class, args);
//    }
//}
public class GymManagementApplication {
    public static void main(String[] args) {
        try {
            SpringApplication.run(GymManagementApplication.class, args);
        } catch (Exception ex) {
            System.err.println("Failed bean: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
}