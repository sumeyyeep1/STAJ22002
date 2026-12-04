package com.yaltes.healthboard;
import com.sun.net.httpserver.HttpServer;
import com.yaltes.healthboard.check.HttpChecker;
import com.yaltes.healthboard.model.CheckResult;
import com.yaltes.healthboard.model.CheckType;
import org.junit.jupiter.api.Test;
import java.io.IOException;
import java.net.InetSocketAddress;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class HttpCheckerTest {
    @Test
    void shouldReturnSuccessWhenStatusCodeIs200() throws Exception {

        HttpServer server = HttpServer.create(
                new InetSocketAddress(0), 0
        );

        server.createContext("/", exchange -> {
            exchange.sendResponseHeaders(200, -1);
            exchange.close();
        });

        server.start();

        try {
            int port = server.getAddress().getPort(); //adres ile ip ve port bilgisini içeren nesne döner getport ile port numarası da alınır.
            String url = "http://localhost:" + port + "/";
            HttpChecker checker = new HttpChecker();
            CheckResult result = checker.check(url, 3000);
            assertTrue(result.ok());
            assertEquals(CheckType.HTTP, result.type());


        } finally {
            server.stop(0);
        }
    }
        @Test
        void shouldReturnNotFoundWhenStatusCodeIs404() throws Exception {

            HttpServer server = HttpServer.create(
                    new InetSocketAddress(0), 0
            );

            server.createContext("/", exchange -> {
                exchange.sendResponseHeaders(404, -1);
                exchange.close();
            });

            server.start();

            try {
                int port = server.getAddress().getPort(); //adres ile ip ve port bilgisini içeren nesne döner getport ile port numarası da alınır.
                String url = "http://localhost:" + port + "/";
                HttpChecker checker = new HttpChecker();
                CheckResult result = checker.check(url, 3000);
                assertFalse(result.ok());
                assertEquals(CheckType.HTTP, result.type());


            } finally {
                server.stop(0);
            }
        }
            @Test
            void shouldReturnInternalServerErrorWhenStatusCodeIs500() throws Exception {

                HttpServer server = HttpServer.create(
                        new InetSocketAddress(0), 0
                );

                server.createContext("/", exchange -> {
                    exchange.sendResponseHeaders(500, -1);
                    exchange.close();
                });

                server.start();

                try {
                    int port = server.getAddress().getPort(); //adres ile ip ve port bilgisini içeren nesne döner getport ile port numarası da alınır.
                    String url = "http://localhost:" + port + "/";
                    HttpChecker checker = new HttpChecker();
                    CheckResult result = checker.check(url, 3000);
                    assertFalse(result.ok());
                    assertEquals(CheckType.HTTP, result.type());


                } finally {
                    server.stop(0);
                }
            }
                @Test
                void shouldReturnConnectionError() {
             HttpChecker checker = new HttpChecker();
             CheckResult result = checker.check("http://localhost:9999",3000);
             assertFalse(result.ok());

                }
                @Test
    void shouldReturnTimeout() throws Exception{
                    HttpServer server = HttpServer.create(
                            new InetSocketAddress(0), 0
                    );
                    server.createContext("/", exchange -> {
                        try {
                            Thread.sleep(3000);
                            exchange.sendResponseHeaders(200, -1);
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        } finally {
                            exchange.close();
                        }
                    });

                    try {
                        int port = server.getAddress().getPort(); //adres ile ip ve port bilgisini içeren nesne döner getport ile port numarası da alınır.
                        String url = "http://localhost:" + port + "/";
                        HttpChecker checker = new HttpChecker();
                        CheckResult result = checker.check(url, 500);
                        assertFalse(result.ok());
                        assertEquals(CheckType.HTTP, result.type());


                    } finally {
                        server.stop(0);
                    }

                }
    }

