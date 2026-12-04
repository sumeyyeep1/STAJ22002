package com.yaltes.healthboard;
import com.yaltes.healthboard.check.TcpChecker;
import com.yaltes.healthboard.model.CheckResult;
import org.junit.jupiter.api.Test;
import java.net.ServerSocket;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TcpCheckerTest {
@Test
void shouldConnectSuccessfully() throws Exception {
    // serversocket ile kendi bilgisayarımızda belirli bir portta tcp bağlantılarını almaya kabul etmiş hale getiriyoruz.
    try (ServerSocket serverSocket = new ServerSocket(0)) {
        int port = serverSocket.getLocalPort();
        TcpChecker checker = new TcpChecker(); // metot statik değil , check instance metot nesne üzerinden çağırıyoruz.
        CheckResult result = checker.check("localhost", port, 3000);
        assertTrue(result.ok());
    }
}
@Test
void shouldFailWhenConnectionIsRefused() throws Exception{
    int port;
    try(ServerSocket serverSocket =new ServerSocket(0)) {
         port = serverSocket.getLocalPort();    // blok kapandıktan sonra serversocket kapanır.False durumunu test etmek için try bloğunu burada kapatıyoruz.
    }
            TcpChecker checker= new TcpChecker(); // metot statik değil
            CheckResult result =checker.check("localhost",port,3000);
            assertFalse(result.ok());

    }

}


