package com.portfolio.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.nullValue;

import java.util.Map;
import java.util.UUID;

import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.portfolio.api.model.Booking;
import com.portfolio.api.model.BookingDates;
import com.portfolio.config.Config;

/** Each test creates its own booking, so the tests can run in any order or at the same time. */
public class BookingApiTest {
    private final BookingClient api = new BookingClient();
    private String token;

    @BeforeClass(alwaysRun = true)
    public void getToken() {
        token = api.login(Config.get("api.user"), Config.get("api.password"))
                .then().statusCode(200).extract().path("token");
    }

    @Test
    public void createdBookingCanBeRead() {
        Booking booking = newBooking();
        int id = create(booking);
        Booking saved = api.get(id).then().statusCode(200).extract().as(Booking.class);
        assertThat(saved).isEqualTo(booking);
    }

    @Test
    public void bookingCanBeFoundByName() {
        Booking booking = newBooking();
        int id = create(booking);
        api.findByName(booking.firstname(), booking.lastname())
                .then().statusCode(200).body("bookingid", hasItem(id));
    }

    @Test
    public void bookingCanBeUpdated() {
        Booking old = newBooking();
        int id = create(old);
        Booking changed = new Booking(old.firstname(), old.lastname(), 999, false,
                old.bookingdates(), "Late checkout");
        api.update(id, changed, token).then().statusCode(200);
        assertThat(api.get(id).as(Booking.class)).isEqualTo(changed);
    }
    
    @Test
    public void onlyPriceChangesWithPatch() {
        Booking old = newBooking();
        int id = create(old);
        api.patch(id, Map.of("totalprice", 500), token).then().statusCode(200);
        
        Booking expected = new Booking(old.firstname(), old.lastname(), 500,
                old.depositpaid(), old.bookingdates(), old.additionalneeds());
        assertThat(api.get(id).as(Booking.class)).isEqualTo(expected);
    }

    @Test
    public void deletedBookingIsGone() {
        int id = create(newBooking());
        // This API answers 201 for a delete. 200 or 204 would be the usual choice.
        api.delete(id, token).then().statusCode(201);
        api.get(id).then().statusCode(404);
    }

    @Test
    public void updateWithoutTokenIsRefused() {
        Booking booking = newBooking();
        int id = create(booking);
        api.updateWithoutToken(id, booking).then().statusCode(403);
    }

    @Test
    public void wrongPasswordGivesNoToken() {
        // This API answers 200 even for a bad login. 401 would be the usual choice.
        api.login(Config.get("api.user"), "wrong").then().statusCode(200)
                .body("token", nullValue())
                .body("reason", equalTo("Bad credentials"));
    }

    private int create(Booking booking) {
        return api.create(booking).then().statusCode(200).extract().path("bookingid");
    }

    /** A random last name keeps this test's data apart from other people's on the shared site. */
    private static Booking newBooking() {
        String lastname = "Test" + UUID.randomUUID().toString().substring(0, 8);
        return new Booking("Asha", lastname, 150, true,
                new BookingDates("2027-03-01", "2027-03-05"), "Breakfast");
    }
    
    
}
