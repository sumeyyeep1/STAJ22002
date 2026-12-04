package com.yaltes.healthboard.model;
import java.util.List;
//Yml dosyasıki alanları eşlemek için
public record DeviceSettings(
        String name,
        String group,
        String host,
        List<CheckType> checkTypes,
        Integer port,
        String url
) {
}