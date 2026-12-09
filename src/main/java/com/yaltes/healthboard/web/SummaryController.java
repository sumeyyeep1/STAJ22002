package com.yaltes.healthboard.web;
import com.yaltes.healthboard.model.DeviceHealth;
import com.yaltes.healthboard.model.DeviceStatus;
import com.yaltes.healthboard.model.DeviceSummary;
import com.yaltes.healthboard.service.HealthCheckService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/summary")
public class SummaryController {
    private final HealthCheckService healthCheckService;
    public SummaryController(HealthCheckService healthCheckService){
        this.healthCheckService = healthCheckService;
    }
    @GetMapping
public DeviceSummary getSummary(){

        List<DeviceHealth> devices = healthCheckService.getAllDeviceStatuses();
        long upCount = devices.stream()
                .filter(device -> device.status() == DeviceStatus.UP)
                .count();
        long downCount = devices.stream()
                .filter(device -> device.status() == DeviceStatus.DOWN)
                .count();

        long degradedCount = devices.stream()
                .filter(device -> device.status() == DeviceStatus.DEGRADED)
                .count();

        long unknownCount = devices.stream()
                .filter(device -> device.status() == DeviceStatus.UNKNOWN)
                .count();
        long totalDevices = devices.size();

        return new DeviceSummary(upCount,downCount,degradedCount,unknownCount,totalDevices);

    }
}
