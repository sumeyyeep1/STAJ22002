package com.yaltes.healthboard.check;
import java.net.http.HttpClient;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.io.IOException;
import com.yaltes.healthboard.model.CheckResult;
import com.yaltes.healthboard.model.CheckType;
import org.springframework.stereotype.Component;

@Component
public class HttpChecker {
    public CheckResult check(String url,int timeout){
        long startTime = System.currentTimeMillis();
    HttpClient client =HttpClient.newHttpClient() ; // yeni istemci
    HttpRequest request=HttpRequest.newBuilder()
               .uri(URI.create(url))
                .timeout(Duration.ofMillis(timeout))
                .GET()
                .build();// yeni istek
        try {
            HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString()); // http isteği gönderir yanıtı ise string türünde okumayı sağlar.
            int statusCode = response.statusCode();
            boolean success = statusCode >= 200 && statusCode < 300; // durum kodu 200 300 arasında ise true değilse false olur
            long responseTime = System.currentTimeMillis() - startTime;

            return new CheckResult(
                    CheckType.HTTP,
                    url,
                    success,
                    responseTime,
                    "HTTP Status: " + statusCode
            );
        }
            catch (IOException | InterruptedException e) {
                if(e instanceof InterruptedException){
                    Thread.currentThread().interrupt();
                }
                long responseTime = System.currentTimeMillis() - startTime;
                return new CheckResult(
                        CheckType.HTTP,
                        url,
                        false,
                        responseTime,
                        " "+ e.getMessage()
                );
            }

    }
}
