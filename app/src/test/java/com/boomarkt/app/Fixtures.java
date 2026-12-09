package com.boomarkt.app;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/** Loads JSON API fixtures from {@code src/test/resources/fixtures}. */
final class Fixtures {

    private Fixtures() {
    }

    static JSONObject load(String name) {
        String path = "fixtures/" + name;
        try (InputStream in = Fixtures.class.getClassLoader().getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalArgumentException("Missing fixture: " + path);
            }
            return new JSONObject(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException | JSONException e) {
            throw new IllegalStateException("Could not read fixture: " + path, e);
        }
    }

    /** Loads a fixture and removes the given top-level keys. */
    static JSONObject loadWithout(String name, String... keys) {
        JSONObject json = load(name);
        for (String key : keys) {
            json.remove(key);
        }
        return json;
    }
}
