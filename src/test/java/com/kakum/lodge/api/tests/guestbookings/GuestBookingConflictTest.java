package com.kakum.lodge.api.tests.guestbookings;

import com.kakum.lodge.api.base.BaseTest;
import com.kakum.lodge.api.models.BookingCase;
import com.kakum.lodge.api.specs.Endpoints;
import com.kakum.lodge.api.utils.IdempotencyKeys;
import com.kakum.lodge.api.utils.TestDataReader;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static com.kakum.lodge.api.specs.ResponseSpecs.error;
import static io.restassured.RestAssured.given;
import static java.net.HttpURLConnection.HTTP_CONFLICT;
import static org.hamcrest.Matchers.containsString;

@Feature("Guest booking")
@DisplayName("Clash with another booking: POST /api/cabins/{cabinId}/bookings")
class GuestBookingConflictTest extends BaseTest {

    @ParameterizedTest(name = "{0}")
    @MethodSource("overlaps")
    @TmsLink("TC-GBK-004")
    @Tag("guarantee")
    @Severity(SeverityLevel.BLOCKER)
    @DisplayName("TC-GBK-004: an overlapping booking is refused")
    @Description("A second guest asks for nights that are already taken. "
            + "The API must answer 409, name the taken dates, and store nothing.")
    void overlappingBookingIsRefused(BookingCase overlap) {
        // given a cabin that is already booked
        long cabinId = newCabin();
        newGuestBooking(cabinId, IdempotencyKeys.unique(), VALID_BOOKING.toGuestRequest());

        // when another guest asks for some of the same nights
        given().spec(API)
                .header(IdempotencyKeys.HEADER, IdempotencyKeys.unique())
                .body(overlap.booking().toGuestRequest())
        .when()
                .post(Endpoints.GUEST_BOOKINGS, cabinId)
        .then()
                .spec(error(HTTP_CONFLICT))
                .body("message", containsString(VALID_BOOKING.checkIn()))
                .body("message", containsString(VALID_BOOKING.checkOut()));

        // then only the first booking exists
        expectBookingCount(cabinId, 1);
    }

    static Stream<BookingCase> overlaps() {
        return TestDataReader.readCases("bookings/overlapping-stays.json", BookingCase.class);
    }
}
