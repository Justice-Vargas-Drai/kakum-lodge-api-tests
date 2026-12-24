package com.kakum.lodge.api.tests.bookings;

import com.kakum.lodge.api.base.BaseTest;
import com.kakum.lodge.api.specs.Endpoints;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.kakum.lodge.api.specs.ResponseSpecs.error;
import static io.restassured.RestAssured.given;
import static java.net.HttpURLConnection.HTTP_NOT_FOUND;
import static java.net.HttpURLConnection.HTTP_NO_CONTENT;
import static org.hamcrest.Matchers.emptyString;

@Feature("Front-desk bookings")
@DisplayName("Cancel a booking: DELETE /api/bookings/{id}")
class DeleteBookingTest extends BaseTest {

    @Test
    @TmsLink("TC-BKG-005")
    @DisplayName("TC-BKG-005: a booking can be deleted")
    @Description("After a delete the booking must really be gone.")
    void bookingIsDeleted() {
        long bookingId = newFrontDeskBooking(newCabin());

        given().spec(API)
        .when()
                .delete(Endpoints.BOOKING, bookingId)
        .then()
                .statusCode(HTTP_NO_CONTENT)
                .body(emptyString());

        given().spec(API)
        .when()
                .get(Endpoints.BOOKING, bookingId)
        .then()
                .spec(error(HTTP_NOT_FOUND));
    }

    @Test
    @TmsLink("TC-BKG-012")
    @DisplayName("TC-BKG-012: an unknown booking cannot be deleted")
    @Description("Deleting a booking that does not exist is a 404.")
    void unknownBookingIsNotFound() {
        given().spec(API)
        .when()
                .delete(Endpoints.BOOKING, UNKNOWN_ID)
        .then()
                .spec(error(HTTP_NOT_FOUND));
    }
}
