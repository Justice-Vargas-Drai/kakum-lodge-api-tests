package com.kakum.lodge.api.tests.guestbookings;

import com.kakum.lodge.api.base.BaseTest;
import com.kakum.lodge.api.models.BookingCase;
import com.kakum.lodge.api.models.KeyCase;
import com.kakum.lodge.api.models.UnreadableRequest;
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

import java.util.stream.Stream;

import static com.kakum.lodge.api.specs.ResponseSpecs.error;
import static io.restassured.RestAssured.given;
import static java.net.HttpURLConnection.HTTP_BAD_REQUEST;
import static java.net.HttpURLConnection.HTTP_NOT_FOUND;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasKey;

@Feature("Guest booking")
@DisplayName("Refuse a bad booking: POST /api/cabins/{cabinId}/bookings")
class InvalidGuestBookingTest extends BaseTest {

    private static final UnreadableRequest UNREADABLE =
            TestDataReader.readOne("bookings/unreadable-request.json", UnreadableRequest.class);

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidDates")
    @TmsLink("TC-GBK-007")
    @DisplayName("TC-GBK-007: invalid dates are refused")
    @Description("The message must tell the guest which date rule was broken.")
    void invalidDatesAreRefused(BookingCase invalid) {
        given().spec(API)
                .header(IdempotencyKeys.HEADER, IdempotencyKeys.unique())
                .body(invalid.booking().toGuestRequest())
        .when()
                .post(Endpoints.GUEST_BOOKINGS, newCabin())
        .then()
                .spec(error(HTTP_BAD_REQUEST))
                .body("message", equalTo(invalid.message()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidFields")
    @TmsLink("TC-GBK-008")
    @DisplayName("TC-GBK-008: invalid fields are refused")
    @Description("The error must name the field, so the app can show the message beside it.")
    void invalidFieldIsRefused(BookingCase invalid) {
        given().spec(API)
                .header(IdempotencyKeys.HEADER, IdempotencyKeys.unique())
                .body(invalid.booking().toGuestRequest())
        .when()
                .post(Endpoints.GUEST_BOOKINGS, newCabin())
        .then()
                .spec(error(HTTP_BAD_REQUEST))
                .body("fields", hasKey(invalid.field()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidKeys")
    @TmsLink("TC-GBK-009")
    @DisplayName("TC-GBK-009: an unusable key is refused")
    @Description("Without a usable key the API could not recognise a retry.")
    void invalidKeyIsRefused(KeyCase invalid) {
        given().spec(API)
                .headers(invalid.toHeaders())
                .body(VALID_BOOKING.toGuestRequest())
        .when()
                .post(Endpoints.GUEST_BOOKINGS, newCabin())
        .then()
                .spec(error(HTTP_BAD_REQUEST));
    }

    @Test
    @TmsLink("TC-GBK-010")
    @DisplayName("TC-GBK-010: an unknown cabin is refused")
    @Description("The guest must be told the cabin does not exist.")
    void unknownCabinIsRefused() {
        given().spec(API)
                .header(IdempotencyKeys.HEADER, IdempotencyKeys.unique())
                .body(VALID_BOOKING.toGuestRequest())
        .when()
                .post(Endpoints.GUEST_BOOKINGS, UNKNOWN_ID)
        .then()
                .spec(error(HTTP_NOT_FOUND));
    }

    @Test
    @TmsLink("TC-GBK-011")
    @DisplayName("TC-GBK-011: a body that is not JSON is refused")
    @Description("A broken request is the client's mistake: 400, never a server error.")
    void brokenJsonIsRefused() {
        given().spec(API)
                .header(IdempotencyKeys.HEADER, IdempotencyKeys.unique())
                .body(UNREADABLE.body())
        .when()
                .post(Endpoints.GUEST_BOOKINGS, newCabin())
        .then()
                .spec(error(HTTP_BAD_REQUEST));
    }

    @Test
    @TmsLink("TC-GBK-012")
    @DisplayName("TC-GBK-012: a cabin id that is not a number is refused")
    @Description("The error must name the part of the address that is wrong.")
    void nonNumericCabinIdIsRefused() {
        given().spec(API)
                .header(IdempotencyKeys.HEADER, IdempotencyKeys.unique())
                .body(VALID_BOOKING.toGuestRequest())
        .when()
                .post(Endpoints.GUEST_BOOKINGS, UNREADABLE.cabinId())
        .then()
                .spec(error(HTTP_BAD_REQUEST))
                .body("fields", hasKey("cabinId"));
    }

    static Stream<BookingCase> invalidDates() {
        return TestDataReader.readCases("bookings/invalid-dates.json", BookingCase.class);
    }

    static Stream<BookingCase> invalidFields() {
        return TestDataReader.readCases("bookings/invalid-fields.json", BookingCase.class);
    }

    static Stream<KeyCase> invalidKeys() {
        return TestDataReader.readCases("bookings/invalid-keys.json", KeyCase.class);
    }
}
