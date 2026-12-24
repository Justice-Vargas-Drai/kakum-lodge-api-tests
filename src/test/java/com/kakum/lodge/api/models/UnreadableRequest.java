package com.kakum.lodge.api.models;

/** Input the API cannot read: a body that is not JSON, and a cabin id that is not a number. */
public record UnreadableRequest(String body, String cabinId) {
}
