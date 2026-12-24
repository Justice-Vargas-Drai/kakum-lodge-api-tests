package com.kakum.lodge.api.tests.history;

import com.kakum.lodge.api.base.BaseTest;
import com.kakum.lodge.api.models.BookingData;
import com.kakum.lodge.api.specs.Endpoints;
import com.kakum.lodge.api.utils.TestDataReader;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.kakum.lodge.api.specs.ResponseSpecs.error;
import static com.kakum.lodge.api.specs.ResponseSpecs.matches;
import static io.restassured.RestAssured.given;
import static java.net.HttpURLConnection.HTTP_NOT_FOUND;
import static java.net.HttpURLConnection.HTTP_NO_CONTENT;
import static java.net.HttpURLConnection.HTTP_OK;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;

@Feature("Booking history")
@DisplayName("Read the history: GET /api/bookings/{id}/history")
class BookingHistoryTest extends BaseTest {

    @Test
    @TmsLink("TC-HIS-001")
    @DisplayName("TC-HIS-001: every change to a booking is kept")
    @Description("History settles disputes, so it must survive even after the booking is deleted.")
    void everyChangeIsKept() {
        long cabinId = newCabin();
        long bookingId = newFrontDeskBooking(cabinId);
        BookingData changed = TestDataReader.readOne("bookings/changed-booking.json", BookingData.class);
        given().spec(API).body(changed.toFrontDeskRequest(cabinId))
                .put(Endpoints.BOOKING, bookingId).then().statusCode(HTTP_OK);
        given().spec(API)
                .delete(Endpoints.BOOKING, bookingId).then().statusCode(HTTP_NO_CONTENT);

        given().spec(API)
        .when()
                .get(Endpoints.BOOKING_HISTORY, bookingId)
        .then()
                .spec(matches(HTTP_OK, "booking-history"))
                .body("type", contains("CREATED", "CHANGED", "DELETED"))
                .body("booking.id", everyItem(equalTo(Math.toIntExact(bookingId))))
                .body("booking.guestName",
                        contains(VALID_BOOKING.guestName(), changed.guestName(), changed.guestName()));
    }

    @Test
    @TmsLink("TC-HIS-002")
    @DisplayName("TC-HIS-002: an unknown booking has no history")
    @Description("An id that never existed is a 404, not an empty list.")
    void unknownBookingIsNotFound() {
        given().spec(API)
        .when()
                .get(Endpoints.BOOKING_HISTORY, UNKNOWN_ID)
        .then()
                .spec(error(HTTP_NOT_FOUND));
    }
}
