package com.yaltes.healthboard.model;
public record DeviceSummary(
        long totalDevices,
        long up,
        long down,
        long degraded,
        long unknown
)
{}