# Kakum Lodge API tests

Automated tests for the [Kakum Lodge API](https://github.com/Justice-Vargas-Drai/spring-web-c-kakum-lodge). They send real HTTP requests to all 13 operations and prove two guarantees above all: **a retried booking creates nothing new**, and **an overlapping booking is refused**.

- [Test plan](TESTPLAN.md): what is tested, and why
- [Test note](TESTNOTE.md): results, findings and known gaps
- [Pipeline runs](https://github.com/Justice-Vargas-Drai/kakum-lodge-api-tests/actions): each one has its Allure report attached
- [Sample report](docs/sample-allure-report.html): download it and open it in a browser
- [Postman collection](postman/kakum-lodge-api.postman_collection.json): the API explored by hand

## Run the tests

You need **JDK 21**, **Maven 3.9** and **Git**. The commands work in Git Bash and in Windows PowerShell.

**1. Start the API** in one terminal, and leave it running:

```
git clone https://github.com/Justice-Vargas-Drai/spring-web-c-kakum-lodge
cd spring-web-c-kakum-lodge
```

Then run `./mvnw spring-boot:run` in Git Bash, or `.\mvnw.cmd spring-boot:run` in PowerShell. It is ready when http://localhost:8080/swagger-ui.html opens.

**2. Run the suite** in a second terminal:

```
git clone https://github.com/Justice-Vargas-Drai/kakum-lodge-api-tests
cd kakum-lodge-api-tests
mvn test
```

Expect `Tests run: 72, Failures: 0`.

| To | Run |
| --- | --- |
| Run only the two guarantees | `mvn test "-Dtest=GuestBookingRetryTest,GuestBookingConflictTest"` |
| Test an API at another address | `mvn test "-Dapi.baseUri=http://localhost:9090"` |

The default address is in `src/test/resources/config/dev.properties`.

## Run them in Docker

This needs only Docker, with the API running on your machine as above:

```
docker build -t kakum-lodge-api-tests .
docker run --rm kakum-lodge-api-tests
```

On Linux, use `docker run --rm --network host kakum-lodge-api-tests "-Dapi.baseUri=http://localhost:8080"`.

## See the report

After a local run, with [Node.js](https://nodejs.org) 22 or newer:

```
npx --yes allure@3.34.1 awesome target/allure-results --single-file --output allure-report
```

Open `allure-report/index.html`. Each test shows its test plan ID, and the request it sent and the response it got.

## The pipeline

[`api-tests.yml`](.github/workflows/api-tests.yml) runs on every push and pull request. It starts the latest `main` of the API, runs this suite in its container, and publishes `allure-report` and `test-results` on the run's page, **even when a test fails**. One failing test turns the run red: [this run](https://github.com/Justice-Vargas-Drai/kakum-lodge-api-tests/actions/runs/51607759485) broke one assertion on purpose to prove it.

## Where things are

| Folder in `src/test` | Holds |
| --- | --- |
| `java/.../tests` | The tests, one package per area of the API and one class per operation or rule |
| `java/.../base` | Shared set-up, such as a new cabin for each test |
| `java/.../specs` | API paths, and the request and response rules every test shares |
| `java/.../models`, `utils`, `config` | Request bodies, test-data reader, settings |
| `resources/testdata` | Test inputs as JSON. Dates are days from today, so they never expire |
| `resources/schemas` | The response shapes the API promises |

To add a case to a data-driven test, add a row to its JSON file. No Java changes are needed.
