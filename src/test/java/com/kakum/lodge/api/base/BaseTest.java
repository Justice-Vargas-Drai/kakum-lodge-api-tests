package com.kakum.lodge.api.base;

import com.kakum.lodge.api.models.BookingCase;
import com.kakum.lodge.api.models.BookingData;
import com.kakum.lodge.api.models.BookingRequest;
import com.kakum.lodge.api.models.CabinCase;
import com.kakum.lodge.api.models.CabinRequest;
import com.kakum.lodge.api.specs.Endpoints;
import com.kakum.lodge.api.specs.RequestSpecs;
import com.kakum.lodge.api.utils.IdempotencyKeys;
import com.kakum.lodge.api.utils.TestDataReader;
import io.restassured.specification.RequestSpecification;

import java.util.stream.Stream;

import static io.restassured.RestAssured.given;
import static java.net.HttpURLConnection.HTTP_CREATED;
import static java.net.HttpURLConnection.HTTP_OK;
import static org.hamcrest.Matchers.equalTo;

/** Shared request set-up, valid data, and the preconditions tests start from. */
public abstract class BaseTest {

    protected static final RequestSpecification API = RequestSpecs.json();

    protected static final CabinRequest VALID_CABIN =
            TestDataReader.readOne("cabins/valid-cabin.json", CabinRequest.class);
    protected static final BookingData VALID_BOOKING =
            TestDataReader.readOne("bookings/valid-booking.json", BookingData.class);
    protected static final long UNKNOWN_ID = TestDataReader.readOne("unknown-id.json", Long.class);

    /** A new cabin for each test, so tests never share data. */
    protected static long newCabin() {
        return idOf(given().spec(API).body(VALID_CABIN), Endpoints.CABINS);
    }

    protected static long newGuestBooking(long cabinId, String key, BookingRequest booking) {
        return idOf(given().spec(API).header(IdempotencyKeys.HEADER, key).body(booking),
                Endpoints.GUEST_BOOKINGS, cabinId);
    }

    protected static long newFrontDeskBooking(long cabinId) {
        return idOf(given().spec(API).body(VALID_BOOKING.toFrontDeskRequest(cabinId)), Endpoints.BOOKINGS);
    }

    protected static void expectBookingCount(long cabinId, int expected) {
        given().spec(API).queryParam("cabinId", cabinId)
                .when().get(Endpoints.BOOKINGS)
                .then().statusCode(HTTP_OK).body("size()", equalTo(expected));
    }

    // Data sources used by more than one test class

    protected static Stream<CabinCase> invalidCabins() {
        return TestDataReader.readCases("cabins/invalid-cabins.json", CabinCase.class);
    }

    protected static Stream<BookingCase> invalidBookings() {
        return TestDataReader.readCases("bookings/invalid-front-desk-bookings.json", BookingCase.class);
    }

    protected static Stream<BookingCase> invalidDates() {
        return TestDataReader.readCases("bookings/invalid-dates.json", BookingCase.class);
    }

    private static long idOf(RequestSpecification request, String path, Object... pathParams) {
        return request.when().post(path, pathParams)
                .then().statusCode(HTTP_CREATED)
                .extract().jsonPath().getLong("id");
    }
}
