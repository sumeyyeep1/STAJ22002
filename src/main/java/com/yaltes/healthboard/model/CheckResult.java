package com.yaltes.healthboard.model;

public record CheckResult(CheckType type,String target,boolean ok ,long responseTimeMs, String message) {
}
