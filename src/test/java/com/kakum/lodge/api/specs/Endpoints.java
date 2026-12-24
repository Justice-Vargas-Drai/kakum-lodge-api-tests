package com.kakum.lodge.api.specs;

/** The API's paths, kept in one place. */
public final class Endpoints {

    public static final String CABINS = "/api/cabins";
    public static final String CABIN = "/api/cabins/{id}";
    public static final String GUEST_BOOKINGS = "/api/cabins/{cabinId}/bookings";
    public static final String QUOTE = "/api/cabins/{cabinId}/quote";
    public static final String BOOKINGS = "/api/bookings";
    public static final String BOOKING = "/api/bookings/{id}";
    public static final String BOOKING_HISTORY = "/api/bookings/{id}/history";

    private Endpoints() { }
}
