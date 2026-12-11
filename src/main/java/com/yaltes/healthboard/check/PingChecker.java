package com.yaltes.healthboard.check;
import com.yaltes.healthboard.model.CheckResult;
import com.yaltes.healthboard.model.CheckType;
import org.springframework.stereotype.Component;
import java.net.InetAddress;
import java.io.IOException;
import java.net.UnknownHostException;

@Component
public class PingChecker {
    //ping kontrolü yapacak metot tanımlıyoruz.
    public CheckResult check(String host, int timeout) {
        long startTime = System.currentTimeMillis();
        try {
            InetAddress address = InetAddress.getByName(host); // hostnamei verilen adresi nesnesini oluşturur.
            boolean reachable = address.isReachable(timeout); // belirtilen süre içerisinde adrese ulaşılıp ulaşılmadığını kontrol eder.
            long responseTime = System.currentTimeMillis() - startTime;
            // Belirtilen süre içinde bağlantı kurulabildiyse başarılı mesaj döndürülür.
            if (reachable) {
                return new CheckResult(
                        CheckType.PING,
                        host,
                        reachable,
                        responseTime,
                        "Connection successful"
                );
            } else {
                // Başarısız CheckResult döndür
                return new CheckResult(
                        CheckType.PING,
                        host,
                        reachable,
                        responseTime,
                        "Ping check failed: Host is unreachable"
                );
            }

        }
        catch (UnknownHostException e) {
            long responseTime = System.currentTimeMillis() - startTime;
            System.out.println("UnknownHostException yakalandı");
            return new CheckResult(
                    CheckType.TCP,
                    host ,
                    false,
                    responseTime,
                    "Hostname çözümlenemedi: " + host
            );
        }
        catch (IOException e) {
            long responseTime = System.currentTimeMillis() - startTime;
            return new CheckResult(
                    CheckType.PING,
                    host,
                    false,
                    responseTime,
                    "Ping check failed: " + e.getMessage()
            );
        }
    }
}






