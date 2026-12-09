package com.boomarkt.app;

import static com.google.common.truth.Truth.assertThat;

import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

@RunWith(RobolectricTestRunner.class)
public class EventTest {

    private static Calendar utc(Date date) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTime(date);
        return cal;
    }

    @Test
    public void parsesBasicFields() {
        Event event = new Event(Fixtures.load("event.json"));

        assertThat(event.id).isEqualTo("evt-001");
        assertThat(event.getOwnerID()).isEqualTo("brand-001");
        assertThat(event.name).isEqualTo("Latte Art Night");
        assertThat(event.description).isEqualTo("Live latte art competition.");
        assertThat(event.cover).isEqualTo("/img/evt-001/cover.jpg");
        assertThat(event.getPrice()).isEqualTo("5.00");
    }

    @Test
    public void parsesIso8601StartTimeFromApi() {
        Event event = new Event(Fixtures.load("event.json"));

        assertThat(event.getStartTime()).isNotNull();
        Calendar start = utc(event.getStartTime());
        assertThat(start.get(Calendar.YEAR)).isEqualTo(2015);
        assertThat(start.get(Calendar.MONTH)).isEqualTo(Calendar.DECEMBER);
        assertThat(start.get(Calendar.DAY_OF_MONTH)).isEqualTo(22);
        assertThat(start.get(Calendar.HOUR_OF_DAY)).isEqualTo(23);
        assertThat(start.get(Calendar.MINUTE)).isEqualTo(0);
        assertThat(start.get(Calendar.SECOND)).isEqualTo(42);
    }

    @Test
    public void parsesEndTimeAndDate() {
        Event event = new Event(Fixtures.load("event.json"));

        assertThat(event.getEndTime()).isNotNull();
        Calendar end = utc(event.getEndTime());
        assertThat(end.get(Calendar.MONTH)).isEqualTo(Calendar.DECEMBER);
        assertThat(end.get(Calendar.DAY_OF_MONTH)).isEqualTo(23);
        assertThat(end.get(Calendar.HOUR_OF_DAY)).isEqualTo(2);
        assertThat(end.get(Calendar.MINUTE)).isEqualTo(30);

        assertThat(event.getDate()).isEqualTo(event.getStartTime());
        assertThat(event.getEndTime()).isGreaterThan(event.getStartTime());
    }

    @Test
    public void parsesLegacySpaceSeparatedTimestamps() throws Exception {
        JSONObject json = Fixtures.load("event.json");
        json.put("startTime", "2016-03-05 18:45:00");

        Calendar start = utc(new Event(json).getStartTime());

        assertThat(start.get(Calendar.MONTH)).isEqualTo(Calendar.MARCH);
        assertThat(start.get(Calendar.DAY_OF_MONTH)).isEqualTo(5);
        assertThat(start.get(Calendar.HOUR_OF_DAY)).isEqualTo(18);
        assertThat(start.get(Calendar.MINUTE)).isEqualTo(45);
    }

    @Test
    public void malformedTimestampIsNull() throws Exception {
        JSONObject json = Fixtures.load("event.json");
        json.put("startTime", "next tuesday");

        assertThat(new Event(json).getStartTime()).isNull();
    }

    @Test
    public void parsesEmbeddedLocationAsEstablishment() {
        Event event = new Event(Fixtures.load("event.json"));

        assertThat(event.location).isNotNull();
        assertThat(event.location.id).isEqualTo("est-001");
        assertThat(event.location.ownerID).isEqualTo("brand-001");
        assertThat(event.location.latitude).isWithin(1e-9).of(-0.2105);
    }

    @Test
    public void missingLocationIsNull() {
        Event event = new Event(Fixtures.loadWithout("event.json", "location"));

        assertThat(event.location).isNull();
        assertThat(event.name).isEqualTo("Latte Art Night");
    }
}
