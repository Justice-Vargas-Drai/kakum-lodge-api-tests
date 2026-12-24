# Test note

**Result:** all 72 tests pass against the Kakum Lodge API. The suite covers all 13 operations.

## Can these tests fail?

A test that cannot fail proves nothing, so the rules were broken on purpose in copies of the API:

| Change to the API | Tests that failed |
| --- | --- |
| Stop recognising a repeated key | 1: the retry test |
| Remove the overlap check | 5: every overlap case |
| Rename `guestName` to `guest` in the guest booking response | 9: every test that checks a successful guest booking's body |

The pipeline fails too: [this run](https://github.com/Justice-Vargas-Drai/kakum-lodge-api-tests/actions/runs/51607759485) has one assertion broken on purpose.

## Why it is built this way

- **The retry test counts bookings.** The API correctly answers 201 both times, so the status alone cannot show a duplicate.
- **Every test makes its own cabin.** Tests run in random order and never affect each other.
- **Schemas require the promised fields but allow new ones.** Seasonal pricing will add fields, and that should not break the suite.
- **The tests live in their own repository.** The API is tested exactly as submitted, from the outside, as a real client would use it.

## Findings in the API

These are reported here, not fixed, because the suite must not change the API.

| Finding | Risk |
| --- | --- |
| The front desk can double-book: an overlapping `POST /api/bookings` returns 201 | High. It is a known limit in the API's `DESIGN.md`, but a guest could still lose their cabin |
| 50 guests can book a cabin that sleeps 2 | Medium. The contract sets no limit |
| Deleting a cabin leaves its bookings behind | Medium. Guests would hold bookings for a cabin that is gone |
| Broken JSON sent to `POST /api/bookings` gets an error body without `message` or `fields` | Low. The client cannot show a helpful message |

## Not covered

Load, simultaneous requests and security. The API's own tests cover simultaneous bookings.
