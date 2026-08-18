package org.example.bai3.dto;

public record BookingExtraction(
        String guestName,
        String checkInDate,
        int durationNights,
        String roomType
) {}
