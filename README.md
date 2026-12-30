# Java Selenium portfolio project

[![Tests](https://github.com/aditya-kr-clavis/java-selenium-portfolio/actions/workflows/tests.yml/badge.svg)](https://github.com/aditya-kr-clavis/java-selenium-portfolio/actions/workflows/tests.yml)



Automated tests for two free practice sites:

* **UI tests** for [Sauce Demo](https://www.saucedemo.com), a small online shop. They cover login, sorting, the cart and checkout.
* **API tests** for [Restful Booker](https://restful-booker.herokuapp.com/apidoc/index.html), a hotel booking API. They cover creating, reading, updating and deleting a booking, plus login and permission checks.

Built with Java 17, Selenium 4, REST Assured, TestNG, AssertJ, Maven and ExtentReports.

## Run it

You need JDK 17 or newer, Maven and Chrome. Selenium finds the matching browser driver by itself.

|What you want|Command|
|-|-|
|Run everything|`mvn test`|
|UI tests only|`mvn test -Dsuite=ui`|
|API tests only|`mvn test -Dsuite=api`|
|No browser window|`mvn test -Dheadless=true`|
|Another browser|`mvn test -Dbrowser=firefox` (or `edge`)|

In Windows PowerShell, put quotes around each `-D` option, for example `mvn test "-Dsuite=api"`.

After a run, open `target/report.html`. A failed UI test has a screenshot there.
## Test results dashboard

Each test result is saved in PostgreSQL and shown in Grafana.
<img width="959" height="459" alt="grafana" src="https://github.com/user-attachments/assets/f19a3911-5484-4a25-a223-3e35a9d00b2f" />
<img width="653" height="250" alt="Screenshot 2026-12-29 173157" src="https://github.com/user-attachments/assets/faeaa9ea-f2b9-47fc-b8ce-4d9dc46ff716" />
<img width="634" height="245" alt="Screenshot 2026-12-29 173142" src="https://github.com/user-attachments/assets/116e6239-bd77-46e7-861d-07e4f4a62cdb" />



## What each part is for

|Part|Why it exists|
|-|-|
|`config`|Site addresses and settings live in one file, so moving to another environment needs no code change.|
|`driver`|One place opens and closes browsers. Each test thread gets its own.|
|`pages`|Each page of the shop has one class that knows its buttons and fields. If the design changes, you fix one class and not every test. This is the Page Object Model.|
|`api` (main)|`BookingClient` knows how to call the API. The records in `model` describe the JSON.|
|`ui` and `api` (test)|The tests. They read like steps a user takes, and only they contain checks.|
|`listeners`|Writes the HTML report and takes a screenshot on failure.|

## Choices worth explaining in an interview

* **Why no `Thread.sleep`?** A fixed sleep is either too long or too short. `BasePage` waits only until the element is ready.
* **Why `data-test` locators?** They are added for testing, so they usually survive a change of design. Long XPaths often do not.
* **Why `ThreadLocal` for the browser?** Tests run three at a time. Without it, two tests could control the same browser.
* **Why does each test create its own data?** Tests can then run in any order, and one failure does not cause others.
* **Why does the API client contain no checks?** The same method can then be used for tests that should pass and tests that should be refused.
* **What problem did you debug?** Creating a booking failed with status 418. REST Assured's `ContentType.JSON` sends several types in the `Accept` header, but this API takes only `application/json`. Sending that exact value fixed it.
* **What looked odd in the API?** It answers 200 for a wrong password and 201 for a delete. The tests record what it does today, and comments say what would be usual.



## Run it in Docker

You only need Docker. Run all tests in one container:

    docker build -t portfolio-tests .
    docker run --rm portfolio-tests

Run the UI tests on Selenium Grid:

    docker compose run --rm --build tests
    docker compose down

