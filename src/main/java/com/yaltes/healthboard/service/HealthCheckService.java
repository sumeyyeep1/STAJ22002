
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
import java.util.concurrent.ConcurrentHashMap;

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

    // Tek bir cihazın kontrollerini gerçekleştirir.
    private DeviceHealth checkDevice(DeviceSettings device) {

        List<CheckResult> checks = new ArrayList<>();

        for (CheckType checkType : device.checkTypes()) {

            switch (checkType) {

                case PING:
                    checks.add(
                            pingChecker.check(device.host(), TIMEOUT)
                    );
                    break;

                case TCP:
                    checks.add(
                            tcpChecker.check(
                                    device.host(),
                                    device.port(),
                                    TIMEOUT
                            )
                    );
                    break;

                case HTTP:
                    checks.add(
                            httpChecker.check(device.url(), TIMEOUT)
                    );
                    break;
            }
        }

        // Bütün kontroller tamamlandıktan sonra genel durum hesaplanır.
        DeviceStatus status = calculateStatus(checks);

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
    @Scheduled(fixedDelay = 15000)
    public void checkAllDevices() {

        for (DeviceSettings device : deviceProperties.devices()) {

            DeviceHealth health = checkDevice(device);

            // Sonuç ConcurrentHashMap içerisine kaydedilir.
            deviceStatuses.put(device.name(), health);

            log.info("Device: {} | Status: {}",
                    health.name(), health.status());
        }
    }

    // Dışarıdan güncel cihaz durumlarını okumak için kullanılır.
    public List<DeviceHealth> getAllDeviceStatuses() {
        return List.copyOf(deviceStatuses.values());
    }
}

