package com.yaltes.healthboard.model;

import java.time.LocalDateTime;
import java.util.List;

public record DeviceHealth(String name, String group, String host, DeviceStatus status, LocalDateTime lastChecked, List<CheckResult> checks) {
}
