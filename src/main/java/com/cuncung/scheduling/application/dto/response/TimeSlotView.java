package com.cuncung.scheduling.application.dto.response;

import java.time.LocalTime;

public record TimeSlotView(
    LocalTime startTime,
    LocalTime endTime,
    boolean available,
    int remainingCapacity,
    String reason) {}
