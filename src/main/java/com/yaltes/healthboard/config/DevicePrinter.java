package com.yaltes.healthboard.config;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
@Component
    public class DevicePrinter implements CommandLineRunner //bu interface uygulama başladıktan sonra kodları bir kere çalıştır demek.
{
    private final DeviceProperties deviceConfig;

    public DevicePrinter(DeviceProperties deviceProperties) {

        this.deviceConfig = deviceProperties;
    }

        @Override
        public void run(String... args) // metin türünde birden çok parametre alabiliyor
        {

            System.out.println("Healthboard başlatıldı!");
            System.out.println(deviceConfig.devices());
        }
    }

