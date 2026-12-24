package com.kakum.lodge.api.tests.bookings;

import com.kakum.lodge.api.base.BaseTest;
import com.kakum.lodge.api.specs.Endpoints;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.kakum.lodge.api.specs.ResponseSpecs.error;
import static com.kakum.lodge.api.specs.ResponseSpecs.matches;
import static io.restassured.RestAssured.given;
import static java.net.HttpURLConnection.HTTP_NOT_FOUND;
import static java.net.HttpURLConnection.HTTP_OK;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.equalTo;

@Feature("Front-desk bookings")
@DisplayName("Read bookings: GET /api/bookings and /api/bookings/{id}")
class ReadBookingTest extends BaseTest {

    @Test
    @TmsLink("TC-BKG-002")
    @DisplayName("TC-BKG-002: one booking can be read")
    @Description("The stored booking must match what was sent.")
    void bookingCanBeRead() {
        long cabinId = newCabin();
        long bookingId = newFrontDeskBooking(cabinId);

        given().spec(API)
        .when()
                .get(Endpoints.BOOKING, bookingId)
        .then()
                .spec(matches(HTTP_OK, "booking"))
                .body("id", equalTo(Math.toIntExact(bookingId)))
                .body("cabinId", equalTo(Math.toIntExact(cabinId)))
                .body("checkIn", equalTo(VALID_BOOKING.checkIn()))
                .body("checkOut", equalTo(VALID_BOOKING.checkOut()))
                .body("guests", equalTo(VALID_BOOKING.guests()))
                .body("guestName", equalTo(VALID_BOOKING.guestName()))
                .body("phone", equalTo(VALID_BOOKING.phone()));
    }

    @Test
    @TmsLink("TC-BKG-003")
    @DisplayName("TC-BKG-003: the list shows only the chosen cabin's bookings")
    @Description("Two cabins have a booking each; asking for one must not show the other.")
    void listShowsOnlyTheChosenCabin() {
        long cabinId = newCabin();
        long bookingId = newFrontDeskBooking(cabinId);
        newFrontDeskBooking(newCabin());

        given().spec(API)
                .queryParam("cabinId", cabinId)
        .when()
                .get(Endpoints.BOOKINGS)
        .then()
                .spec(matches(HTTP_OK, "booking-list"))
                // The cabin is new, so its own booking must be the only one listed
                .body("id", contains(Math.toIntExact(bookingId)))
                .body("cabinId", contains(Math.toIntExact(cabinId)));
    }

    @Test
    @TmsLink("TC-BKG-007")
    @DisplayName("TC-BKG-007: an unknown booking is not found")
    @Description("Reading a booking that does not exist is a 404.")
    void unknownBookingIsNotFound() {
        given().spec(API)
        .when()
                .get(Endpoints.BOOKING, UNKNOWN_ID)
        .then()
                .spec(error(HTTP_NOT_FOUND));
    }
}
