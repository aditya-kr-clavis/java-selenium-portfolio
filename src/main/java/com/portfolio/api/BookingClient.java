package com.portfolio.api;

import com.portfolio.api.model.Booking;
import com.portfolio.config.Config;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.Map;

/**
 * Knows how to call the booking API. It returns the raw response and checks nothing,
 * so the same method serves both passing and failing test cases.
 */
public class BookingClient {
    private final RequestSpecification spec = new RequestSpecBuilder()
            .setBaseUri(Config.get("api.url"))
            .setContentType(ContentType.JSON)
            // Plain text on purpose: ContentType.JSON sends a list of types and this API answers 418 to it.
            .setAccept("application/json")
            .build();

    public Response login(String username, String password) {
        return request().body(Map.of("username", username, "password", password)).post("/auth");
    }

    public Response create(Booking booking) {
        return request().body(booking).post("/booking");
    }

    public Response get(int id) {
        return request().get("/booking/{id}", id);
    }

    public Response findByName(String firstname, String lastname) {
        return request().queryParam("firstname", firstname).queryParam("lastname", lastname).get("/booking");
    }

    public Response update(int id, Booking booking, String token) {
        return request().cookie("token", token).body(booking).put("/booking/{id}", id);
    }
    
    public Response patch(int id, Map<String, Object> changes, String token) {
        return request().cookie("token", token).body(changes).patch("/booking/{id}", id);
    }

    public Response updateWithoutToken(int id, Booking booking) {
        return request().body(booking).put("/booking/{id}", id);
    }

    public Response delete(int id, String token) {
        return request().cookie("token", token).delete("/booking/{id}", id);
    }

    private RequestSpecification request() {
        return RestAssured.given().spec(spec);
    }
}
