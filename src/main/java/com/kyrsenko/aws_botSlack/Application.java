package com.kyrsenko.aws_botSlack;

import com.kyrsenko.aws_botSlack.controller.PingController;
import com.kyrsenko.aws_botSlack.controller.SlackController;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;




@SpringBootApplication
// We use direct @Import instead of @ComponentScan to speed up cold starts
// @ComponentScan(basePackages = "com.kyrsenko.aws_botSlack.controller")
@Import({ SlackController.class, PingController.class })
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}