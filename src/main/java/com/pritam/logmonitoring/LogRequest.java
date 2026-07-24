package com.pritam.logmonitoring;

public record LogRequest(String serviceName, String level, String message) {
}
