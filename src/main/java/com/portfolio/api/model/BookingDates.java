package com.portfolio.api.model;

/** Dates as yyyy-MM-dd text, the way the API sends them. */
public record BookingDates(String checkin, String checkout) {
}
