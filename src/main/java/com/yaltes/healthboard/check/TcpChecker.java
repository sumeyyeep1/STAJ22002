package com.yaltes.healthboard.check;
import com.yaltes.healthboard.model.CheckResult;
import com.yaltes.healthboard.model.CheckType;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.*;

@Component
public class TcpChecker {
    public CheckResult check(String host, int port, int timeout){
        long startTime = System.currentTimeMillis();
        try(Socket socket = new Socket()) // bağlantı kurmak için socket nesnesi oluşturuyoruz.
        {
            InetSocketAddress adres = new InetSocketAddress(host, port); // bağlanmak istediğimiz hedef adres ve portu birlikte ifade eder.
            socket.connect(adres, timeout); //socket nesnesi üzerinden belirlediğimiz adrese bağlantı kurmayı deneriz.
            long responseTime = System.currentTimeMillis() - startTime;
            return new CheckResult( //yeni nesne oluşturup direkt o nesneyi döndürüyoruz.
                    CheckType.TCP,
                    host+":"+port,
                    true,
                    responseTime,
                    "Connection successful"
            );
        }
        //Bağlantı belirlenen süre içinde kurulamazsa
        catch(SocketTimeoutException e){
            long responseTime = System.currentTimeMillis() - startTime;
         return new CheckResult(
                 CheckType.TCP,
                 host+":"+port,
                 false,
                 responseTime,
                 "Bağlantı kurulamadı." + e.getMessage()
         );
        }
        catch (UnknownHostException e) {
            long responseTime = System.currentTimeMillis() - startTime;
            System.out.println("UnknownHostException yakalandı");
            return new CheckResult(
                    CheckType.TCP,
                    host + ":" + port,
                    false,
                    responseTime,
                    "Hostname çözümlenemedi: " + host
            );
        }
        catch(ConnectException e){
            long responseTime = System.currentTimeMillis() - startTime;
            return new CheckResult(
                    CheckType.TCP,
                    host+":"+port,
                    false,
                    responseTime,
                    "Bağlantı reddedildi."+ e.getMessage()
            );
        }
        catch(IOException e){
            long responseTime = System.currentTimeMillis() - startTime;
            return new CheckResult(
                    CheckType.TCP,
                    host+":"+port,
                    false,
                    responseTime,
                    "Bağlantı kurulamadı."+ e.getMessage()
            );
        }

    }
}
