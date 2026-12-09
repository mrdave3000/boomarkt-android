package com.boomarkt.app;

import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/** Null-safe helpers for reading API payloads field by field. */
final class Json {

    /** Timestamp formats sent by the API, in order of preference. All are UTC. */
    private static final String[] DATE_FORMATS = {
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd HH:mm:ss",
    };

    private Json() {
    }

    /** Returns the string value, or {@code null} if the key is missing or JSON null. */
    static String string(JSONObject obj, String key) {
        if (obj == null || obj.isNull(key)) {
            return null;
        }
        return obj.optString(key, null);
    }

    /** Returns the parsed UTC timestamp, or {@code null} if missing or unparseable. */
    static Date date(JSONObject obj, String key) {
        String raw = string(obj, key);
        if (raw == null) {
            return null;
        }
        for (String pattern : DATE_FORMATS) {
            // SimpleDateFormat is not thread-safe, so create one per parse.
            SimpleDateFormat format = new SimpleDateFormat(pattern, Locale.US);
            format.setTimeZone(TimeZone.getTimeZone("UTC"));
            format.setLenient(false);
            try {
                return format.parse(raw);
            } catch (ParseException ignored) {
                // try the next format
            }
        }
        return null;
    }
}
