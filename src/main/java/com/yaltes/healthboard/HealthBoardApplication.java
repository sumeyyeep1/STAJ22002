package com.yaltes.healthboard;
import com.yaltes.healthboard.check.TcpChecker;
import com.yaltes.healthboard.model.CheckResult;
import com.yaltes.healthboard.service.HealthCheckService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.io.IOException;
@EnableScheduling
@ConfigurationPropertiesScan // properties anastasyonuyla oluşmuş sınıfları bul ve kaydet
@SpringBootApplication
public class HealthBoardApplication {

    public static void main(String[] args) throws IOException {
        SpringApplication.run(HealthBoardApplication.class, args); // spring uygulamasını başlatır.
        TcpChecker checker = new TcpChecker();
        CheckResult sonuc = checker.check("google.com", 443, 3000);
        System.out.println(sonuc);
        CheckResult sonuc2 = checker.check("google.com", 12345, 3000);
        System.out.println(sonuc2);

        }
    @Bean
    CommandLineRunner runSequential(HealthCheckService service) {
        return args -> service.checkAllDevicesSequential();
    }
}