package com.kakum.lodge.api.tests.cabins;

import com.kakum.lodge.api.base.BaseTest;
import com.kakum.lodge.api.specs.Endpoints;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.kakum.lodge.api.specs.ResponseSpecs.error;
import static com.kakum.lodge.api.specs.ResponseSpecs.matches;
import static io.restassured.RestAssured.given;
import static java.net.HttpURLConnection.HTTP_NOT_FOUND;
import static java.net.HttpURLConnection.HTTP_OK;
import static org.hamcrest.Matchers.comparesEqualTo;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;

@Feature("Cabins")
@DisplayName("Read cabins: GET /api/cabins and /api/cabins/{id}")
class ReadCabinTest extends BaseTest {

    @Test
    @TmsLink("TC-CAB-003")
    @DisplayName("TC-CAB-003: one cabin can be read")
    @Description("The stored cabin must match what was sent.")
    void cabinCanBeRead() {
        long cabinId = newCabin();

        given().spec(API)
        .when()
                .get(Endpoints.CABIN, cabinId)
        .then()
                .spec(matches(HTTP_OK, "cabin"))
                .body("id", equalTo((int) cabinId))
                .body("name", equalTo(VALID_CABIN.name()))
                .body("sleeps", equalTo(VALID_CABIN.sleeps()))
                .body("nightlyRate", comparesEqualTo(VALID_CABIN.nightlyRate()));
    }

    @Test
    @TmsLink("TC-CAB-004")
    @DisplayName("TC-CAB-004: the list includes a new cabin")
    @Description("Only the cabin this test created is checked, so other data cannot break it.")
    void listIncludesANewCabin() {
        long cabinId = newCabin();

        given().spec(API)
        .when()
                .get(Endpoints.CABINS)
        .then()
                .statusCode(HTTP_OK)
                .contentType(ContentType.JSON)
                .body("id", hasItem((int) cabinId));
    }

    @Test
    @TmsLink("TC-CAB-008")
    @DisplayName("TC-CAB-008: an unknown cabin is not found")
    @Description("Reading a cabin that does not exist is a 404.")
    void unknownCabinIsNotFound() {
        given().spec(API)
        .when()
                .get(Endpoints.CABIN, UNKNOWN_ID)
        .then()
                .spec(error(HTTP_NOT_FOUND));
    }
}
