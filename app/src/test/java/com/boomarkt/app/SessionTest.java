package com.boomarkt.app;

import static com.google.common.truth.Truth.assertThat;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.test.core.app.ApplicationProvider;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.util.UUID;

@RunWith(RobolectricTestRunner.class)
public class SessionTest {

    private SharedPreferences prefs;

    @Before
    public void setUp() {
        prefs = ApplicationProvider.getApplicationContext()
                .getSharedPreferences("boomarkt-test", Context.MODE_PRIVATE);
        prefs.edit().clear().commit();
    }

    @Test
    public void generatesUuidDeviceIdOnFirstLaunch() {
        Session session = new Session(prefs);

        String id = session.getDeviceID();
        assertThat(id).isNotNull();
        assertThat(UUID.fromString(id).toString()).isEqualTo(id);
    }

    @Test
    public void deviceIdIsStableAcrossSessions() {
        String first = new Session(prefs).getDeviceID();
        String second = new Session(prefs).getDeviceID();

        assertThat(second).isEqualTo(first);
    }

    @Test
    public void keepsExistingDeviceId() {
        prefs.edit().putString("DeviceID", "existing-device").commit();

        assertThat(new Session(prefs).getDeviceID()).isEqualTo("existing-device");
    }

    @Test
    public void introIsNotViewedByDefault() {
        assertThat(new Session(prefs).checkIntro()).isFalse();
    }

    @Test
    public void introViewedFlagIsPersisted() {
        new Session(prefs).setIntroViewed(true);

        assertThat(new Session(prefs).checkIntro()).isTrue();
    }

    @Test
    public void emailIsPersisted() {
        new Session(prefs).setEmail("user@example.com");

        assertThat(prefs.getString("email", null)).isEqualTo("user@example.com");
    }
}
