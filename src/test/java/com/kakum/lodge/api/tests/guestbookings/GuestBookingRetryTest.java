package com.kakum.lodge.api.tests.guestbookings;

import com.kakum.lodge.api.base.BaseTest;
import com.kakum.lodge.api.models.BookingData;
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
import org.junit.jupiter.api.Test;

import static com.kakum.lodge.api.specs.ResponseSpecs.UNPROCESSABLE_CONTENT;
import static com.kakum.lodge.api.specs.ResponseSpecs.error;
import static com.kakum.lodge.api.specs.ResponseSpecs.matches;
import static io.restassured.RestAssured.given;
import static java.net.HttpURLConnection.HTTP_CREATED;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.equalTo;

@Feature("Guest booking")
@DisplayName("Retry a booking: POST /api/cabins/{cabinId}/bookings")
class GuestBookingRetryTest extends BaseTest {

    @Test
    @TmsLink("TC-GBK-002")
    @Tag("guarantee")
    @Severity(SeverityLevel.BLOCKER)
    @DisplayName("TC-GBK-002: a retried booking creates no duplicate")
    @Description("The same request is sent twice with the same key, as an app does when the network drops. "
            + "The guest must get the original booking back, and the cabin must hold exactly one booking.")
    void retriedBookingCreatesNoDuplicate() {
        // given a booking that has already succeeded
        long cabinId = newCabin();
        String key = IdempotencyKeys.unique();
        long originalId = newGuestBooking(cabinId, key, VALID_BOOKING.toGuestRequest());

        // when the app sends exactly the same request again
        given().spec(API)
                .header(IdempotencyKeys.HEADER, key)
                .body(VALID_BOOKING.toGuestRequest())
        .when()
                .post(Endpoints.GUEST_BOOKINGS, cabinId)
        .then()
                .spec(matches(HTTP_CREATED, "guest-booking"))
                .header(IdempotencyKeys.REPLAYED_HEADER, "true")
                .header("Location", endsWith("/api/bookings/" + originalId))
                .body("id", equalTo(Math.toIntExact(originalId)));

        // then the cabin still holds one booking
        expectBookingCount(cabinId, 1);
    }

    @Test
    @TmsLink("TC-GBK-003")
    @DisplayName("TC-GBK-003: a key cannot be reused for a different booking")
    @Description("Replaying the old booking would hide the change from the guest, so the API must refuse.")
    void reusedKeyIsRefused() {
        long cabinId = newCabin();
        String key = IdempotencyKeys.unique();
        newGuestBooking(cabinId, key, VALID_BOOKING.toGuestRequest());
        BookingData different = TestDataReader.readOne("bookings/changed-booking.json", BookingData.class);

        given().spec(API)
                .header(IdempotencyKeys.HEADER, key)
                .body(different.toGuestRequest())
        .when()
                .post(Endpoints.GUEST_BOOKINGS, cabinId)
        .then()
                .spec(error(UNPROCESSABLE_CONTENT))
                .body("message", containsString(key));

        expectBookingCount(cabinId, 1);
    }
}
