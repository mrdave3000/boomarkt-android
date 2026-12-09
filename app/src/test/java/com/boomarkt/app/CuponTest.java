package com.boomarkt.app;

import static com.google.common.truth.Truth.assertThat;

import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public class CuponTest {

    @Test
    public void parsesAllFieldsFromApiResponse() {
        Cupon cupon = new Cupon(Fixtures.load("cupon.json"));

        assertThat(cupon.id).isEqualTo("cup-001");
        assertThat(cupon.ownerID).isEqualTo("brand-001");
        assertThat(cupon.name).isEqualTo("2x1 Cold Brew");
        assertThat(cupon.description).isEqualTo("Buy one, get one free every Tuesday.");
        assertThat(cupon.cover).isEqualTo("/img/cup-001/cover.jpg");
    }

    @Test
    public void missingOwnerStillKeepsId() {
        Cupon cupon = new Cupon(Fixtures.loadWithout("cupon.json", "owner"));

        assertThat(cupon.id).isEqualTo("cup-001");
        assertThat(cupon.ownerID).isNull();
        assertThat(cupon.name).isEqualTo("2x1 Cold Brew");
    }

    @Test
    public void emptyObjectDoesNotThrow() {
        Cupon cupon = new Cupon(new JSONObject());

        assertThat(cupon.id).isNull();
        assertThat(cupon.name).isNull();
    }

    @Test
    public void setOwnerLinksBrand() {
        Cupon cupon = new Cupon(Fixtures.load("cupon.json"));
        Brand brand = new Brand(Fixtures.load("brand.json"));

        cupon.setOwner(brand);

        assertThat(cupon.owner).isSameInstanceAs(brand);
    }
}
