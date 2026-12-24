package com.kakum.lodge.api.tests.cabins;

import com.kakum.lodge.api.base.BaseTest;
import com.kakum.lodge.api.models.CabinCase;
import com.kakum.lodge.api.models.CabinRequest;
import com.kakum.lodge.api.specs.Endpoints;
import com.kakum.lodge.api.utils.TestDataReader;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static com.kakum.lodge.api.specs.ResponseSpecs.error;
import static com.kakum.lodge.api.specs.ResponseSpecs.matches;
import static io.restassured.RestAssured.given;
import static java.net.HttpURLConnection.HTTP_BAD_REQUEST;
import static java.net.HttpURLConnection.HTTP_CREATED;
import static org.hamcrest.Matchers.comparesEqualTo;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasKey;

@Feature("Cabins")
@DisplayName("Create a cabin: POST /api/cabins")
class CreateCabinTest extends BaseTest {

    @Test
    @TmsLink("TC-CAB-001")
    @DisplayName("TC-CAB-001: a valid cabin is created")
    @Description("The API answers 201, says where the cabin can be read, and returns the values that were sent.")
    void validCabinIsCreated() {
        expectCreated(VALID_CABIN, postCabin(VALID_CABIN));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("boundaryCabins")
    @TmsLink("TC-CAB-002")
    @DisplayName("TC-CAB-002: values on the accepted limits are created")
    @Description("The smallest size and the lowest rate the contract allows must be accepted.")
    void cabinOnTheLimitIsCreated(CabinCase boundary) {
        expectCreated(boundary.request(), postCabin(boundary.request()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidCabins")
    @TmsLink("TC-CAB-007")
    @DisplayName("TC-CAB-007: an invalid cabin is refused")
    @Description("The error must name the field that is wrong.")
    void invalidCabinIsRefused(CabinCase invalid) {
        postCabin(invalid.request())
                .spec(error(HTTP_BAD_REQUEST))
                .body("fields", hasKey(invalid.field()));
    }

    static Stream<CabinCase> boundaryCabins() {
        return TestDataReader.readCases("cabins/boundary-cabins.json", CabinCase.class);
    }

    static Stream<CabinCase> invalidCabins() {
        return TestDataReader.readCases("cabins/invalid-cabins.json", CabinCase.class);
    }

    private static ValidatableResponse postCabin(CabinRequest cabin) {
        return given().spec(API).body(cabin)
                .when().post(Endpoints.CABINS)
                .then();
    }

    private static void expectCreated(CabinRequest sent, ValidatableResponse response) {
        response.spec(matches(HTTP_CREATED, "cabin"));
        int id = response.extract().path("id");
        response.header("Location", endsWith("/api/cabins/" + id))
                .body("name", equalTo(sent.name()))
                .body("sleeps", equalTo(sent.sleeps()))
                .body("nightlyRate", comparesEqualTo(sent.nightlyRate()));
    }
}
