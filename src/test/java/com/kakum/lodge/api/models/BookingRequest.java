package com.kakum.lodge.api.models;

import com.fasterxml.jackson.annotation.JsonInclude;

/** The body sent to make or change a booking. Empty fields are left out of the JSON. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record BookingRequest(Long cabinId, String checkIn, String checkOut,
                             Integer guests, String guestName, String phone) {
}
