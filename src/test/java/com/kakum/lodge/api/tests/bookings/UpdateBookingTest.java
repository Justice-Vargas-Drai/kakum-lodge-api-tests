package com.kakum.lodge.api.tests.bookings;

import com.kakum.lodge.api.base.BaseTest;
import com.kakum.lodge.api.models.BookingCase;
import com.kakum.lodge.api.models.BookingData;
import com.kakum.lodge.api.specs.Endpoints;
import com.kakum.lodge.api.utils.TestDataReader;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static com.kakum.lodge.api.specs.ResponseSpecs.error;
import static com.kakum.lodge.api.specs.ResponseSpecs.matches;
import static io.restassured.RestAssured.given;
import static java.net.HttpURLConnection.HTTP_BAD_REQUEST;
import static java.net.HttpURLConnection.HTTP_NOT_FOUND;
import static java.net.HttpURLConnection.HTTP_OK;
import static org.hamcrest.Matchers.equalTo;

@Feature("Front-desk bookings")
@DisplayName("Change a booking: PUT /api/bookings/{id}")
class UpdateBookingTest extends BaseTest {

    @Test
    @TmsLink("TC-BKG-004")
    @DisplayName("TC-BKG-004: a booking can be changed")
    @Description("The change must be stored, not only returned.")
    void bookingIsChanged() {
        long cabinId = newCabin();
        long bookingId = newFrontDeskBooking(cabinId);
        BookingData changed = TestDataReader.readOne("bookings/changed-booking.json", BookingData.class);

        given().spec(API)
                .body(changed.toFrontDeskRequest(cabinId))
        .when()
                .put(Endpoints.BOOKING, bookingId)
        .then()
                .spec(matches(HTTP_OK, "booking"))
                .body("id", equalTo((int) bookingId))
                .body("cabinId", equalTo((int) cabinId))
                .body("checkIn", equalTo(changed.checkIn()))
                .body("checkOut", equalTo(changed.checkOut()))
                .body("guests", equalTo(changed.guests()))
                .body("guestName", equalTo(changed.guestName()))
                .body("phone", equalTo(changed.phone()));

        given().spec(API)
        .when()
                .get(Endpoints.BOOKING, bookingId)
        .then()
                .statusCode(HTTP_OK)
                .body("checkIn", equalTo(changed.checkIn()))
                .body("guestName", equalTo(changed.guestName()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidBookings")
    @TmsLink("TC-BKG-006")
    @DisplayName("TC-BKG-006: an invalid change is refused")
    @Description("A bad change must not overwrite a good booking.")
    void invalidChangeIsRefused(BookingCase invalid) {
        long cabinId = newCabin();
        long bookingId = newFrontDeskBooking(cabinId);

        given().spec(API)
                .body(invalid.booking().toFrontDeskRequest(cabinId))
        .when()
                .put(Endpoints.BOOKING, bookingId)
        .then()
                .spec(error(HTTP_BAD_REQUEST))
                .body("message", equalTo(invalid.message()));
    }

    @Test
    @TmsLink("TC-BKG-007")
    @DisplayName("TC-BKG-007: an unknown booking cannot be changed")
    @Description("PUT must not quietly create a new booking.")
    void unknownBookingIsNotFound() {
        given().spec(API)
                .body(VALID_BOOKING.toFrontDeskRequest(newCabin()))
        .when()
                .put(Endpoints.BOOKING, UNKNOWN_ID)
        .then()
                .spec(error(HTTP_NOT_FOUND));
    }

    @Test
    @TmsLink("TC-BKG-008")
    @DisplayName("TC-BKG-008: a booking cannot move to an unknown cabin")
    @Description("A booking must belong to a real cabin.")
    void unknownCabinIsRefused() {
        long bookingId = newFrontDeskBooking(newCabin());

        given().spec(API)
                .body(VALID_BOOKING.toFrontDeskRequest(UNKNOWN_ID))
        .when()
                .put(Endpoints.BOOKING, bookingId)
        .then()
                .spec(error(HTTP_NOT_FOUND));
    }

    static Stream<BookingCase> invalidBookings() {
        return TestDataReader.readCases("bookings/invalid-front-desk-bookings.json", BookingCase.class);
    }
}
