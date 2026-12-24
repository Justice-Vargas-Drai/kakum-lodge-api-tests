package com.kakum.lodge.api.specs;

import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.ResponseSpecification;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.equalTo;

/** What the contract promises about a response: its status, content type and shape. */
public final class ResponseSpecs {

    /** Java's HttpURLConnection has no name for 422: a readable request the API still refuses. */
    public static final int UNPROCESSABLE_CONTENT = 422;

    private ResponseSpecs() { }

    /** A JSON body that matches a file in src/test/resources/schemas. Extra fields are allowed. */
    public static ResponseSpecification matches(int status, String schema) {
        return new ResponseSpecBuilder()
                .expectStatusCode(status)
                .expectContentType(ContentType.JSON)
                .expectBody(matchesJsonSchemaInClasspath("schemas/" + schema + ".json"))
                .build();
    }

    /** The error body every endpoint shares. */
    public static ResponseSpecification error(int status) {
        return new ResponseSpecBuilder()
                .addResponseSpecification(matches(status, "error"))
                .expectBody("status", equalTo(status))
                .build();
    }
}
