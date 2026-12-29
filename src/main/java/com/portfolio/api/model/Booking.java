package com.portfolio.api.model;

/** The JSON body of a booking. The names match the API's field names exactly. */
public record Booking(
        String firstname,
        String lastname,
        int totalprice,
        boolean depositpaid,
        BookingDates bookingdates,
        String additionalneeds) {
}
