package com.kakum.lodge.api.tests.cabins;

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

@Feature("Cabins")
@DisplayName("Remove a cabin: DELETE /api/cabins/{id}")
class DeleteCabinTest extends BaseTest {

    @Test
    @TmsLink("TC-CAB-006")
    @DisplayName("TC-CAB-006: a cabin can be deleted")
    @Description("After a delete the cabin must really be gone.")
    void cabinIsDeleted() {
        long cabinId = newCabin();

        given().spec(API)
        .when()
                .delete(Endpoints.CABIN, cabinId)
        .then()
                .statusCode(HTTP_NO_CONTENT)
                .body(emptyString());

        given().spec(API)
        .when()
                .get(Endpoints.CABIN, cabinId)
        .then()
                .spec(error(HTTP_NOT_FOUND));
    }

    @Test
    @TmsLink("TC-CAB-011")
    @DisplayName("TC-CAB-011: an unknown cabin cannot be deleted")
    @Description("Deleting a cabin that does not exist is a 404.")
    void unknownCabinIsNotFound() {
        given().spec(API)
        .when()
                .delete(Endpoints.CABIN, UNKNOWN_ID)
        .then()
                .spec(error(HTTP_NOT_FOUND));
    }
}
