# Kakum Lodge API: Test Plan

**Author and owner:** Justice Drai | **Version:** 1.1 | **Last updated:** 24 Dec 2026

## 1. Introduction

Kakum Lodge rents out cabins. Its API lets the front desk manage cabins and bookings, and lets guests get a quote and book a cabin. An untested release once double-booked a guest. This plan describes the automated suite that checks the API on every push.

## 2. Scope and objectives

### 2.1 In scope
All 13 operations in section 4: status codes, important headers, response bodies and business rules.

### 2.2 Out of scope
Performance, load and stress testing; security and login (the API has none yet); Swagger UI; the API's own unit tests. The API's source code is never changed.

### 2.3 The two guarantees

| Guarantee | Proved by | How it is proved | Bug it catches |
| --- | --- | --- | --- |
| A retried booking creates nothing new | TC-GBK-002 `GuestBookingRetryTest.retriedBookingCreatesNoDuplicate` | Send the same request and key twice, then count the cabin's bookings: exactly 1 | If the API stopped recognising a repeated key, the retry would be refused with 409 or saved as a second booking. The test expects 201 with the same id and a count of 1, so either result fails it. |
| An overlapping booking is refused | TC-GBK-004 `GuestBookingConflictTest.overlappingBookingIsRefused` | Book a stay, send an overlapping one with a new key: 409, and still exactly 1 booking | If the overlap check were removed or wrong, the second guest would get 201 and the cabin would hold 2 bookings. The test expects 409 and a count of 1, so it fails. |

## 3. Test approach

- **Black-box and automated:** the suite only sends HTTP requests, as a real client would.
- **Risk first:** double-booking hurts guests most, so guest booking gets the most cases.
- **Equivalence partitioning:** one or two values stand for each group of similar inputs.
- **Boundary values:** test each side of a limit, such as 30 and 31 nights.
- **Data-driven:** inputs live in JSON files and feed parameterised tests. Dates are stored as days from today.
- **Independent:** every test creates its own cabin, so order and existing data do not matter.
- **Contract checks:** JSON Schemas require the promised fields and allow new ones, because seasonal pricing will add fields.

## 4. Endpoints

| Area | Operations |
| --- | --- |
| Guest booking | POST `/api/cabins/{cabinId}/bookings` |
| Quote | GET `/api/cabins/{cabinId}/quote` |
| History | GET `/api/bookings/{id}/history` |
| Front-desk bookings | GET, POST `/api/bookings`; GET, PUT, DELETE `/api/bookings/{id}` |
| Cabins | GET, POST `/api/cabins`; GET, PUT, DELETE `/api/cabins/{id}` |

## 5. Test cases

Unless a row says otherwise, the precondition is a new cabin created by the test (sleeps 4, rate 250.50), and the request is valid JSON for 2 guests, checking in 10 days from today for 3 nights. "Error body" means `timestamp`, `status`, `error`, `message` and `fields`. Actual results and pass/fail are recorded by the Allure report on every run.

### 5.1 Guest booking: POST `/api/cabins/{cabinId}/bookings`

| ID | Scenario | Type | Precondition | Request data | Expected result |
| --- | --- | --- | --- | --- | --- |
| TC-GBK-001 | Book a free cabin | Positive | Cabin is free | Valid booking, new key | 201, `Location`, 3 nightly rates, total 751.50 |
| TC-GBK-002 | Retry the same booking | Edge | Booking already made | Same body, same key | 201, same id, `Idempotent-Replayed: true`, exactly 1 booking |
| TC-GBK-003 | Reuse a key for a different booking | Negative | Booking already made | Same key, 3 guests | 422, error body |
| TC-GBK-004 | Book an overlapping stay | Negative | Cabin booked for days 10 to 13 | New key; days 10-13, 8-11, 12-14, 11-12, 9-14 | 409, message gives the taken dates, exactly 1 booking |
| TC-GBK-005 | Same-day turnover | Edge | Cabin booked for days 10 to 13 | Days 13-15; days 8-10 | 201 |
| TC-GBK-006 | Values on the accepted limits | Edge | Cabin is free | Check-in today; 30 nights; 1 guest; 100-character name; 255-character key | 201 |
| TC-GBK-007 | Invalid dates | Negative | Cabin is free | Check-in yesterday; 31 nights; check-out same day; check-out earlier | 400, message names the rule |
| TC-GBK-008 | Invalid fields | Negative | Cabin is free | 0 guests; blank name; 101-character name; phone with 9 digits, 11 digits or not starting with 0; no check-in | 400, `fields` names the field |
| TC-GBK-009 | Invalid key | Negative | Cabin is free | No key; blank key; 256-character key | 400, error body |
| TC-GBK-010 | Unknown cabin | Negative | Cabin does not exist | Valid booking | 404, error body |
| TC-GBK-011 | Body that is not JSON | Negative | Cabin is free | Broken JSON | 400, error body |
| TC-GBK-012 | Cabin id that is not a number | Negative | None | Cabin id `abc` | 400, `fields` names `cabinId` |

### 5.2 Quote and history

| ID | Endpoint | Scenario | Type | Precondition | Request data | Expected result |
| --- | --- | --- | --- | --- | --- | --- |
| TC-QTE-001 | GET `/api/cabins/{cabinId}/quote` | Quote a free stay | Positive | Cabin is free | Days 10-13 | 200, `available: true`, total 751.50 |
| TC-QTE-002 | GET `/api/cabins/{cabinId}/quote` | Quote a taken stay | Edge | Cabin booked for days 10 to 13 | Days 10-13 | 200, `available: false`, taken dates |
| TC-QTE-003 | GET `/api/cabins/{cabinId}/quote` | Invalid dates | Negative | Cabin is free | Check-in yesterday; 31 nights; check-out same day; check-out earlier | 400, message names the rule |
| TC-QTE-004 | GET `/api/cabins/{cabinId}/quote` | Unknown cabin | Negative | Cabin does not exist | Valid dates | 404, error body |
| TC-QTE-005 | GET `/api/cabins/{cabinId}/quote` | Missing check-out | Negative | Cabin is free | Check-in only | 400, `fields` names `checkOut` |
| TC-HIS-001 | GET `/api/bookings/{id}/history` | Read a booking's full history | Positive | Booking created, changed, deleted | Booking id | 200, `CREATED`, `CHANGED`, `DELETED` in order |
| TC-HIS-002 | GET `/api/bookings/{id}/history` | Unknown booking | Negative | Booking never existed | Unknown id | 404, error body |

### 5.3 Front-desk bookings

| ID | Endpoint | Scenario | Type | Precondition | Request data | Expected result |
| --- | --- | --- | --- | --- | --- | --- |
| TC-BKG-001 | POST `/api/bookings` | Create a booking | Positive | Cabin is free | Valid booking | 201, `Location`, body matches the request |
| TC-BKG-002 | GET `/api/bookings/{id}` | Read one booking | Positive | Booking exists | Booking id | 200, body matches the booking |
| TC-BKG-003 | GET `/api/bookings?cabinId=` | List one cabin's bookings | Positive | Two cabins, one booking each | First cabin's id | 200, only that cabin's booking |
| TC-BKG-004 | PUT `/api/bookings/{id}` | Change a booking | Positive | Booking exists | New dates | 200, a later GET shows the change |
| TC-BKG-005 | DELETE `/api/bookings/{id}` | Delete a booking | Positive | Booking exists | Booking id | 204, a later GET returns 404 |
| TC-BKG-006 | POST `/api/bookings` | Invalid booking | Negative | Cabin is free | 0 guests; check-out same day | 400, message names the problem |
| TC-BKG-007 | GET `/api/bookings/{id}` | Read an unknown booking | Negative | Booking does not exist | Unknown id | 404, error body |
| TC-BKG-008 | POST `/api/bookings` | Book an unknown cabin | Negative | Cabin does not exist | Unknown cabin id | 404, error body |
| TC-BKG-009 | PUT `/api/bookings/{id}` | Invalid change | Negative | Booking exists | 0 guests; check-out same day | 400, message names the problem |
| TC-BKG-010 | PUT `/api/bookings/{id}` | Change an unknown booking | Negative | Booking does not exist | Unknown id | 404, error body |
| TC-BKG-011 | PUT `/api/bookings/{id}` | Move a booking to an unknown cabin | Negative | Booking exists | Unknown cabin id | 404, error body |
| TC-BKG-012 | DELETE `/api/bookings/{id}` | Delete an unknown booking | Negative | Booking does not exist | Unknown id | 404, error body |

### 5.4 Cabins

| ID | Endpoint | Scenario | Type | Precondition | Request data | Expected result |
| --- | --- | --- | --- | --- | --- | --- |
| TC-CAB-001 | POST `/api/cabins` | Create a cabin | Positive | None | Valid cabin | 201, `Location`, body matches the request |
| TC-CAB-002 | POST `/api/cabins` | Values on the accepted limits | Edge | None | Sleeps 1; rate 0.00 | 201 |
| TC-CAB-003 | GET `/api/cabins/{id}` | Read one cabin | Positive | Cabin exists | Cabin id | 200, body matches the cabin |
| TC-CAB-004 | GET `/api/cabins` | List cabins | Positive | Cabin exists | None | 200, list includes the new cabin |
| TC-CAB-005 | PUT `/api/cabins/{id}` | Change a cabin | Positive | Cabin exists | New name and rate | 200, a later GET shows the change |
| TC-CAB-006 | DELETE `/api/cabins/{id}` | Delete a cabin | Positive | Cabin exists | Cabin id | 204, a later GET returns 404 |
| TC-CAB-007 | POST `/api/cabins` | Invalid cabin | Negative | None | Blank name; sleeps 0; rate -0.01 | 400, `fields` names the field |
| TC-CAB-008 | GET `/api/cabins/{id}` | Read an unknown cabin | Negative | Cabin does not exist | Unknown id | 404, error body |
| TC-CAB-009 | PUT `/api/cabins/{id}` | Invalid change | Negative | Cabin exists | Blank name; sleeps 0; rate -0.01 | 400, `fields` names the field |
| TC-CAB-010 | PUT `/api/cabins/{id}` | Change an unknown cabin | Negative | Cabin does not exist | Unknown id | 404, error body |
| TC-CAB-011 | DELETE `/api/cabins/{id}` | Delete an unknown cabin | Negative | Cabin does not exist | Unknown id | 404, error body |

## 6. Environment and tools

| Tool | Used for |
| --- | --- |
| Postman | Exploring the API by hand |
| REST Assured, JUnit 5, Maven, Java 21 | The automated suite |
| Docker | Running the suite the same way on any machine |
| GitHub Actions | Running the suite on every push and pull request |
| Allure | The report the manager reads |

The API under test is `spring-web-c-kakum-lodge`, started separately. Its address comes from configuration.

## 7. Deliverables

This plan, the Postman collection, the automated suite, the Dockerfile, the GitHub Actions workflow, a sample Allure report and a short test note.
