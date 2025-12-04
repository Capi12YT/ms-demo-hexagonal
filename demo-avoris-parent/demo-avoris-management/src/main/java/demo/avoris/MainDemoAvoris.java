package demo.avoris;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.transaction.annotation.EnableTransactionManagement;


@SpringBootApplication
@EnableTransactionManagement
@ComponentScan(basePackages = {
        "demo.avoris"
})
public class MainDemoAvoris {

    public static void main(String[] args) {
        SpringApplication.run(MainDemoAvoris.class, args);
    }
}