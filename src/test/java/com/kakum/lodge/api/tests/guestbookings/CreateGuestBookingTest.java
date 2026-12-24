package com.kakum.lodge.api.tests.guestbookings;

import com.kakum.lodge.api.base.BaseTest;
import com.kakum.lodge.api.models.BookingCase;
import com.kakum.lodge.api.specs.Endpoints;
import com.kakum.lodge.api.utils.IdempotencyKeys;
import com.kakum.lodge.api.utils.TestDataReader;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.util.stream.Stream;

import static com.kakum.lodge.api.specs.ResponseSpecs.matches;
import static io.restassured.RestAssured.given;
import static java.net.HttpURLConnection.HTTP_CREATED;
import static org.hamcrest.Matchers.comparesEqualTo;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;

@Feature("Guest booking")
@DisplayName("Book a cabin: POST /api/cabins/{cabinId}/bookings")
class CreateGuestBookingTest extends BaseTest {

    @Test
    @TmsLink("TC-GBK-001")
    @DisplayName("TC-GBK-001: a free cabin is booked at the right price")
    @Description("The guest gets 201, the address of the booking, one rate per night and the correct total.")
    void freeCabinIsBooked() {
        long cabinId = newCabin();

        ValidatableResponse response = given().spec(API)
                    .header(IdempotencyKeys.HEADER, IdempotencyKeys.unique())
                    .body(VALID_BOOKING.toGuestRequest())
                .when()
                    .post(Endpoints.GUEST_BOOKINGS, cabinId)
                .then()
                    .spec(matches(HTTP_CREATED, "guest-booking"));

        int id = response.extract().path("id");
        BigDecimal total = VALID_CABIN.nightlyRate().multiply(BigDecimal.valueOf(VALID_BOOKING.nights()));
        response.header("Location", endsWith("/api/bookings/" + id))
                .body("cabinId", equalTo(Math.toIntExact(cabinId)))
                .body("checkIn", equalTo(VALID_BOOKING.checkIn()))
                .body("checkOut", equalTo(VALID_BOOKING.checkOut()))
                .body("guests", equalTo(VALID_BOOKING.guests()))
                .body("guestName", equalTo(VALID_BOOKING.guestName()))
                .body("phone", equalTo(VALID_BOOKING.phone()))
                .body("nights.size()", equalTo(VALID_BOOKING.nights()))
                .body("nights.rate", everyItem(comparesEqualTo(VALID_CABIN.nightlyRate())))
                .body("totalPrice", comparesEqualTo(total));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("turnovers")
    @TmsLink("TC-GBK-005")
    @DisplayName("TC-GBK-005: one guest can arrive the day another leaves")
    @Description("Proves the overlap rule is not too strict: the checkout day is free for the next guest.")
    void sameDayTurnoverIsAllowed(BookingCase turnover) {
        long cabinId = newCabin();
        newGuestBooking(cabinId, IdempotencyKeys.unique(), VALID_BOOKING.toGuestRequest());

        given().spec(API)
                .header(IdempotencyKeys.HEADER, IdempotencyKeys.unique())
                .body(turnover.booking().toGuestRequest())
        .when()
                .post(Endpoints.GUEST_BOOKINGS, cabinId)
        .then()
                .spec(matches(HTTP_CREATED, "guest-booking"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("limits")
    @TmsLink("TC-GBK-006")
    @DisplayName("TC-GBK-006: values on the accepted limits are booked")
    @Description("Each value is the last one the contract still accepts.")
    void valueOnTheLimitIsBooked(BookingCase limit) {
        long cabinId = newCabin();

        given().spec(API)
                .header(IdempotencyKeys.HEADER, IdempotencyKeys.unique(limit.keyLength()))
                .body(limit.booking().toGuestRequest())
        .when()
                .post(Endpoints.GUEST_BOOKINGS, cabinId)
        .then()
                .spec(matches(HTTP_CREATED, "guest-booking"));
    }

    static Stream<BookingCase> turnovers() {
        return TestDataReader.readCases("bookings/same-day-turnovers.json", BookingCase.class);
    }

    static Stream<BookingCase> limits() {
        return TestDataReader.readCases("bookings/accepted-limits.json", BookingCase.class);
    }
}
