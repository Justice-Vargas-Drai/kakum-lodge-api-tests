package com.kakum.lodge.api.models;

import java.time.LocalDate;
import java.time.ZoneOffset;

/** A booking as written in the JSON test data, with dates as days from today so they never expire. */
public record BookingData(Integer checkInDays, Integer checkOutDays, Integer guests, String guestName, String phone) {

    /** The guest app's body: the cabin is in the path, not in the body. */
    public BookingRequest toGuestRequest() {
        return toFrontDeskRequest(null);
    }

    public BookingRequest toFrontDeskRequest(Long cabinId) {
        return new BookingRequest(cabinId, checkIn(), checkOut(), guests, guestName, phone);
    }

    public String checkIn() {
        return dateFromToday(checkInDays);
    }

    public String checkOut() {
        return dateFromToday(checkOutDays);
    }

    public int nights() {
        return checkOutDays - checkInDays;
    }

    /** UTC, because that is the clock the API uses. */
    private static String dateFromToday(Integer days) {
        return days == null ? null : LocalDate.now(ZoneOffset.UTC).plusDays(days).toString();
    }
}
