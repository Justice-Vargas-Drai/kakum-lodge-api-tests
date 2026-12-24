package com.kakum.lodge.api.tests.bookings;

import com.kakum.lodge.api.base.BaseTest;
import com.kakum.lodge.api.models.BookingCase;
import com.kakum.lodge.api.specs.Endpoints;
import com.kakum.lodge.api.utils.TestDataReader;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static com.kakum.lodge.api.specs.ResponseSpecs.error;
import static com.kakum.lodge.api.specs.ResponseSpecs.matches;
import static io.restassured.RestAssured.given;
import static java.net.HttpURLConnection.HTTP_BAD_REQUEST;
import static java.net.HttpURLConnection.HTTP_CREATED;
import static java.net.HttpURLConnection.HTTP_NOT_FOUND;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.equalTo;

@Feature("Front-desk bookings")
@DisplayName("Make a booking: POST /api/bookings")
class CreateBookingTest extends BaseTest {

    @Test
    @TmsLink("TC-BKG-001")
    @DisplayName("TC-BKG-001: a valid booking is created")
    @Description("The front desk gets 201, the address of the booking and the values that were sent.")
    void validBookingIsCreated() {
        long cabinId = newCabin();

        ValidatableResponse response = given().spec(API)
                    .body(VALID_BOOKING.toFrontDeskRequest(cabinId))
                .when()
                    .post(Endpoints.BOOKINGS)
                .then()
                    .spec(matches(HTTP_CREATED, "booking"));

        int id = response.extract().path("id");
        response.header("Location", endsWith("/api/bookings/" + id))
                .body("cabinId", equalTo((int) cabinId))
                .body("checkIn", equalTo(VALID_BOOKING.checkIn()))
                .body("checkOut", equalTo(VALID_BOOKING.checkOut()))
                .body("guests", equalTo(VALID_BOOKING.guests()))
                .body("guestName", equalTo(VALID_BOOKING.guestName()))
                .body("phone", equalTo(VALID_BOOKING.phone()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidBookings")
    @TmsLink("TC-BKG-006")
    @DisplayName("TC-BKG-006: an invalid booking is refused")
    @Description("The front desk must be told what is wrong.")
    void invalidBookingIsRefused(BookingCase invalid) {
        given().spec(API)
                .body(invalid.booking().toFrontDeskRequest(newCabin()))
        .when()
                .post(Endpoints.BOOKINGS)
        .then()
                .spec(error(HTTP_BAD_REQUEST))
                .body("message", equalTo(invalid.message()));
    }

    @Test
    @TmsLink("TC-BKG-008")
    @DisplayName("TC-BKG-008: an unknown cabin is refused")
    @Description("A booking must belong to a real cabin.")
    void unknownCabinIsRefused() {
        given().spec(API)
                .body(VALID_BOOKING.toFrontDeskRequest(UNKNOWN_ID))
        .when()
                .post(Endpoints.BOOKINGS)
        .then()
                .spec(error(HTTP_NOT_FOUND));
    }

    static Stream<BookingCase> invalidBookings() {
        return TestDataReader.readCases("bookings/invalid-front-desk-bookings.json", BookingCase.class);
    }
}
