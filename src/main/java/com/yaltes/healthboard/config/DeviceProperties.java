package com.yaltes.healthboard.config;
import com.yaltes.healthboard.model.DeviceSettings;
import org.springframework.boot.context.properties.ConfigurationProperties;
import java.util.List;
@ConfigurationProperties(prefix="healthboard") // yml dosyasındaki alanlarla oluşturduğumuz devicehealth alanlarını eşliyor.
public record DeviceProperties(List<DeviceSettings> devices){  //okunan cihaz listesini tutar.
}

