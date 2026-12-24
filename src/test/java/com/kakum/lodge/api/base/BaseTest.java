package com.kakum.lodge.api.base;

import com.kakum.lodge.api.specs.RequestSpecs;
import io.restassured.specification.RequestSpecification;

/** Gives every test class the shared request set-up. */
public abstract class BaseTest {

    protected static final RequestSpecification API = RequestSpecs.json();
}
