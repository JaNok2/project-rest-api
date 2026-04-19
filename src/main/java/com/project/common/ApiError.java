package com.project.common;

import java.time.Instant;
import java.util.Map;
public record ApiError(String message, int status, Instant timestamp, Map<String,Object> details) {}
