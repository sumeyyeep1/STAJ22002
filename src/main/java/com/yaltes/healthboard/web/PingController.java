package com.yaltes.healthboard.web;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
@RestController // sınıfını http isteklerini karşılayacağını belirtir.
@RequestMapping("/api") //Sınıf endpointleri için ortak url başlangıcı
public class PingController {
@GetMapping ("/ping") // adrese get isteği gelirse bu metot çalışır.
    public String Ping(){

    return "Pong";
}
}
