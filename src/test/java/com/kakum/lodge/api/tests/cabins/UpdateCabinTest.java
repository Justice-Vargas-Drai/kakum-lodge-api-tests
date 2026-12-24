package com.kakum.lodge.api.tests.cabins;

import com.kakum.lodge.api.base.BaseTest;
import com.kakum.lodge.api.models.CabinCase;
import com.kakum.lodge.api.models.CabinRequest;
import com.kakum.lodge.api.specs.Endpoints;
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
import static com.kakum.lodge.api.specs.ResponseSpecs.matches;
import static io.restassured.RestAssured.given;
import static java.net.HttpURLConnection.HTTP_BAD_REQUEST;
import static java.net.HttpURLConnection.HTTP_NOT_FOUND;
import static java.net.HttpURLConnection.HTTP_OK;
import static org.hamcrest.Matchers.comparesEqualTo;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasKey;

@Feature("Cabins")
@DisplayName("Change a cabin: PUT /api/cabins/{id}")
class UpdateCabinTest extends BaseTest {

    @Test
    @TmsLink("TC-CAB-005")
    @DisplayName("TC-CAB-005: a cabin can be changed")
    @Description("The change must be stored, not only returned.")
    void cabinIsChanged() {
        long cabinId = newCabin();
        CabinRequest changed = TestDataReader.readOne("cabins/changed-cabin.json", CabinRequest.class);

        given().spec(API)
                .body(changed)
        .when()
                .put(Endpoints.CABIN, cabinId)
        .then()
                .spec(matches(HTTP_OK, "cabin"))
                .body("id", equalTo((int) cabinId))
                .body("name", equalTo(changed.name()))
                .body("sleeps", equalTo(changed.sleeps()))
                .body("nightlyRate", comparesEqualTo(changed.nightlyRate()));

        given().spec(API)
        .when()
                .get(Endpoints.CABIN, cabinId)
        .then()
                .statusCode(HTTP_OK)
                .body("name", equalTo(changed.name()))
                .body("sleeps", equalTo(changed.sleeps()))
                .body("nightlyRate", comparesEqualTo(changed.nightlyRate()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidCabins")
    @TmsLink("TC-CAB-009")
    @DisplayName("TC-CAB-009: an invalid change is refused")
    @Description("The error must name the field that is wrong.")
    void invalidChangeIsRefused(CabinCase invalid) {
        given().spec(API)
                .body(invalid.request())
        .when()
                .put(Endpoints.CABIN, newCabin())
        .then()
                .spec(error(HTTP_BAD_REQUEST))
                .body("fields", hasKey(invalid.field()));
    }

    @Test
    @TmsLink("TC-CAB-010")
    @DisplayName("TC-CAB-010: an unknown cabin cannot be changed")
    @Description("PUT must not quietly create a new cabin.")
    void unknownCabinIsNotFound() {
        given().spec(API)
                .body(VALID_CABIN)
        .when()
                .put(Endpoints.CABIN, UNKNOWN_ID)
        .then()
                .spec(error(HTTP_NOT_FOUND));
    }

    static Stream<CabinCase> invalidCabins() {
        return TestDataReader.readCases("cabins/invalid-cabins.json", CabinCase.class);
    }
}
