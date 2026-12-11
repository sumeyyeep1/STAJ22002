package com.yaltes.healthboard.service;
import com.yaltes.healthboard.check.HttpChecker;
import com.yaltes.healthboard.check.PingChecker;
import com.yaltes.healthboard.check.TcpChecker;
import com.yaltes.healthboard.config.DeviceProperties;
import com.yaltes.healthboard.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

@Service
public class HealthCheckService {

    private static final Logger log =
            LoggerFactory.getLogger(HealthCheckService.class);
    private static final int TIMEOUT = 3000;
    private final PingChecker pingChecker;
    private final HttpChecker httpChecker;
    private final TcpChecker tcpChecker;
    private final DeviceProperties deviceProperties;
    // Güncel cihaz durumlarını saklar.
    private final ConcurrentHashMap<String, DeviceHealth> deviceStatuses =
            new ConcurrentHashMap<>();

    // Constructor Injection
    public HealthCheckService(
            PingChecker pingChecker,
            HttpChecker httpChecker,
            TcpChecker tcpChecker,
            DeviceProperties deviceProperties) {

        this.pingChecker = pingChecker;
        this.httpChecker = httpChecker;
        this.tcpChecker = tcpChecker;
        this.deviceProperties = deviceProperties;
    }
    // Kontrol sonuçlarına göre cihazın genel durumunu belirler.
    private DeviceStatus calculateStatus(List<CheckResult> checks) {

        if (checks.isEmpty()) {
            return DeviceStatus.UNKNOWN;
        }

        if (checks.stream().allMatch(CheckResult::ok)) {
            return DeviceStatus.UP;
        }

        if (checks.stream().anyMatch(CheckResult::ok)) {
            return DeviceStatus.DEGRADED;
        }

        return DeviceStatus.DOWN;
    }
public DeviceHealth getDeviceByName(String name){
        return deviceStatuses.get(name);
}
    // Tek bir cihazın kontrollerini gerçekleştirir.
    private DeviceHealth checkDevice(DeviceSettings device) {
        long startTime = System.currentTimeMillis();
        List<CheckResult> checks = new ArrayList<>();
ExecutorService service = Executors.newVirtualThreadPerTaskExecutor();
        for (CheckType checkType : device.checkTypes()) {

            switch (checkType) {   //checktype türüne göre ilgili kontrolü çalıştırır.

                case PING:
                     service.submit(() -> {
                        checks.add(
                                pingChecker.check(device.host(), TIMEOUT)
                        );
                    });

                    break;

                case TCP:
                        // işlemler thrade yapılmak üzere gönderilir. ve sonuç checks listesine eklenir.
                    service.submit(() -> {
                    checks.add(
                            tcpChecker.check(
                                    device.host(),
                                    device.port(),
                                    TIMEOUT
                            )
                    );
                    });
                    break;

                case HTTP:
                    service.submit(() -> {
                    checks.add(
                            httpChecker.check(device.url(), TIMEOUT)
                    );
                    });
                    break;
            }
        }

        try {
            service.shutdown();
            service.awaitTermination(30, TimeUnit.SECONDS);
            checks.forEach(System.out::println); // checks sonuçlarını her cihaz için terminale yazdırırız.
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        // Bütün kontroller tamamlandıktan sonra genel durum hesaplanır.
        DeviceStatus status = calculateStatus(checks);

        long endTime = System.currentTimeMillis();
    // burada cihaz kontrolünün ne kadar sürdüğü hesaplanır.
        System.out.println("Device :" +device.name() + ", Time:" + (endTime - startTime));
        // Yeni sağlık bilgisi oluşturulur.
        return new DeviceHealth(
                device.name(),
                device.group(),
                device.host(),
                status,
                LocalDateTime.now(),
                checks
        );
    }

    // Bütün cihazları her 15 saniyede bir kontrol eder.
    //@Scheduled(fixedDelay = 15000) // 15 sn aralıklarla çalışmasını sağlar.
    public void checkAllDevices() throws InterruptedException {
//Sabit 3 thread oluşturdu.
       /* ExecutorService executorService = Executors.newFixedThreadPool(3);
        Her görev için ayrı thread oluşturdu.*/
        List<DeviceSettings> devices = deviceProperties.devices();
        if (devices == null) {
            System.out.println("HATA: Cihaz listesi yüklenemedi (null).");
            return;
        }
        if (devices.isEmpty()) {
            System.out.println("Yapılandırma dosyasında cihaz bulunamadı.");
            return;
        }

        ExecutorService executorService =
                Executors.newVirtualThreadPerTaskExecutor();
        long startTime = System.currentTimeMillis(); // işlemin başladığı andaki zaman ms cinsinden verir


        for (DeviceSettings device : deviceProperties.devices()) // devices listesindeki elemanları dolaşır.
         {
             // cihaz kontrollerini gerçekleştiren metot çalışır.
          executorService.submit(() -> {
                 DeviceHealth health = checkDevice(device);

                 // Sonuç ConcurrentHashMap içerisine kaydedilir.
                 deviceStatuses.put(device.name(), health);
                 // kontrol sonuçlarını loga yazdırır.
                 log.info("Device: {} | Status: {}",
                         health.name(), health.status());
         });

        }
        executorService.shutdown(); // executor service e artık yeni görev gönderilmeyeceğini belirtir.
        executorService.awaitTermination(10, TimeUnit.MINUTES); // gönderilen görevlerin tamamlanmasını bekler.
        long endTime = System.currentTimeMillis();
// burada tüm cihazlara görev gönderdikten sonra geçen süre ölçülür sadece, cihaz kontrollerinin bitmesi beklenmez.
        System.out.println("----------"+ (endTime - startTime));
    }
  /*  public void checkAllDevicesSequential() {
        long startTime = System.nanoTime();

        for (DeviceSettings device : deviceProperties.devices()) {
            DeviceHealth health = checkDevice(device);
            deviceStatuses.put(device.name(), health);

            log.info("Device: {} | Status: {}",
                    health.name(), health.status());
        }

        long endTime = System.nanoTime();

        System.out.println("Sequential duration: "
                + (endTime - startTime) / 1_000_000 + " ms");
    }
*/
    // Tüm cihaz bilgileri listeye aktarılır.
    public  List<DeviceHealth> getAllDeviceStatuses() {
        return List.copyOf(deviceStatuses.values());
        // burada deviceStatuses static bir değişken değil ve nesne üzerinden çağırılır.
        // java nesneye ait metot çalışırken onun hangi nesneye ait olduğunu bilir.Bu nedenle healthCheckService nesnesini yazmamıza gerek yok .

    }
}

