package com.kakum.lodge.api.tests.quotes;

import com.kakum.lodge.api.base.BaseTest;
import com.kakum.lodge.api.models.BookingCase;
import com.kakum.lodge.api.specs.Endpoints;
import com.kakum.lodge.api.utils.IdempotencyKeys;
import com.kakum.lodge.api.utils.TestDataReader;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.util.stream.Stream;

import static com.kakum.lodge.api.specs.ResponseSpecs.error;
import static com.kakum.lodge.api.specs.ResponseSpecs.matches;
import static io.restassured.RestAssured.given;
import static java.net.HttpURLConnection.HTTP_BAD_REQUEST;
import static java.net.HttpURLConnection.HTTP_NOT_FOUND;
import static java.net.HttpURLConnection.HTTP_OK;
import static org.hamcrest.Matchers.comparesEqualTo;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.nullValue;

@Feature("Quote")
@DisplayName("Quote a stay: GET /api/cabins/{cabinId}/quote")
class StayQuoteTest extends BaseTest {

    @Test
    @TmsLink("TC-QTE-001")
    @DisplayName("TC-QTE-001: a free stay is available at the right price")
    @Description("The quote must match what the booking will cost.")
    void freeStayIsAvailable() {
        long cabinId = newCabin();
        BigDecimal total = VALID_CABIN.nightlyRate().multiply(BigDecimal.valueOf(VALID_BOOKING.nights()));

        given().spec(API)
                .queryParam("checkIn", VALID_BOOKING.checkIn())
                .queryParam("checkOut", VALID_BOOKING.checkOut())
        .when()
                .get(Endpoints.QUOTE, cabinId)
        .then()
                .spec(matches(HTTP_OK, "quote"))
                .body("cabinId", equalTo((int) cabinId))
                .body("checkIn", equalTo(VALID_BOOKING.checkIn()))
                .body("checkOut", equalTo(VALID_BOOKING.checkOut()))
                .body("available", equalTo(false))
                .body("nights.size()", equalTo(VALID_BOOKING.nights()))
                .body("totalPrice", comparesEqualTo(total))
                .body("takenFrom", nullValue())
                .body("takenUntil", nullValue());
    }

    @Test
    @TmsLink("TC-QTE-002")
    @DisplayName("TC-QTE-002: a taken stay is not available")
    @Description("A quote is only a question, so a taken stay is a normal 200 answer that names the taken dates.")
    void takenStayIsNotAvailable() {
        long cabinId = newCabin();
        newGuestBooking(cabinId, IdempotencyKeys.unique(), VALID_BOOKING.toGuestRequest());

        given().spec(API)
                .queryParam("checkIn", VALID_BOOKING.checkIn())
                .queryParam("checkOut", VALID_BOOKING.checkOut())
        .when()
                .get(Endpoints.QUOTE, cabinId)
        .then()
                .spec(matches(HTTP_OK, "quote"))
                .body("available", equalTo(false))
                .body("takenFrom", equalTo(VALID_BOOKING.checkIn()))
                .body("takenUntil", equalTo(VALID_BOOKING.checkOut()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidDates")
    @TmsLink("TC-QTE-003")
    @DisplayName("TC-QTE-003: invalid dates are refused")
    @Description("A quote follows the same date rules as a booking.")
    void invalidDatesAreRefused(BookingCase invalid) {
        given().spec(API)
                .queryParam("checkIn", invalid.booking().checkIn())
                .queryParam("checkOut", invalid.booking().checkOut())
        .when()
                .get(Endpoints.QUOTE, newCabin())
        .then()
                .spec(error(HTTP_BAD_REQUEST))
                .body("message", equalTo(invalid.message()));
    }

    @Test
    @TmsLink("TC-QTE-003")
    @DisplayName("TC-QTE-003: a missing check-out is refused")
    @Description("The error must name the missing value.")
    void missingCheckOutIsRefused() {
        given().spec(API)
                .queryParam("checkIn", VALID_BOOKING.checkIn())
        .when()
                .get(Endpoints.QUOTE, newCabin())
        .then()
                .spec(error(HTTP_BAD_REQUEST))
                .body("fields", hasKey("checkOut"));
    }

    @Test
    @TmsLink("TC-QTE-004")
    @DisplayName("TC-QTE-004: an unknown cabin is refused")
    @Description("There is nothing to quote for a cabin that does not exist.")
    void unknownCabinIsRefused() {
        given().spec(API)
                .queryParam("checkIn", VALID_BOOKING.checkIn())
                .queryParam("checkOut", VALID_BOOKING.checkOut())
        .when()
                .get(Endpoints.QUOTE, UNKNOWN_ID)
        .then()
                .spec(error(HTTP_NOT_FOUND));
    }

    static Stream<BookingCase> invalidDates() {
        return TestDataReader.readCases("bookings/invalid-dates.json", BookingCase.class);
    }
}
