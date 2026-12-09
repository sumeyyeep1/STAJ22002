package com.yaltes.healthboard.web;
import com.yaltes.healthboard.model.DeviceHealth;
import com.yaltes.healthboard.service.HealthCheckService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
@RestController
@RequestMapping("/api/devices")
// bu sınıftaki endpointin ortak başlangıç adresi
public class DeviceController {
    private final HealthCheckService healthCheckService;
    public DeviceController(HealthCheckService healthCheckService){
        this.healthCheckService = healthCheckService;
    }
        @GetMapping
        //tüm cihazları çağırma metodu.bundan sonra metot tanımlamak zorundayız
        public List<DeviceHealth> getAllDevices() {
   return healthCheckService.getAllDeviceStatuses();
   // healthcheckservice üzerinden metodun döndürdüğü sonuç atanır.
        }
        @GetMapping("/{name}")  //bu adrese get isteği gelirse bu metot çalışacak
    public ResponseEntity<DeviceHealth> GetDeviceByName(@PathVariable String name ){
        DeviceHealth device = healthCheckService.getDeviceByName(name); // controller aldığı adı servis metoduna gönderiyor
    if (device == null ){
        return ResponseEntity.notFound().build(); // durum koduyla cevap döndürür.

    }
    return ResponseEntity.ok(device);
    }
}

