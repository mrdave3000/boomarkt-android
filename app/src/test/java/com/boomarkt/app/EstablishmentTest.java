package com.boomarkt.app;

import static com.google.common.truth.Truth.assertThat;

import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public class EstablishmentTest {

    @Test
    public void parsesAllFieldsFromApiResponse() {
        Establishment est = new Establishment(Fixtures.load("establishment.json"));

        assertThat(est.id).isEqualTo("est-001");
        assertThat(est.name).isEqualTo("Café Quito — La Floresta");
        assertThat(est.cover).isEqualTo("/img/est-001/cover.jpg");
        assertThat(est.phone).isEqualTo("+593 2 555 0101");
        assertThat(est.getWebsite()).isEqualTo("cafequito.example");
        assertThat(est.getAddress()).isEqualTo("Av. 12 de Octubre N24-562");
        assertThat(est.latitude).isWithin(1e-9).of(-0.2105);
        assertThat(est.longitude).isWithin(1e-9).of(-78.4891);
    }

    @Test
    public void readsOwnerIdFromEmbeddedOwnerObject() {
        Establishment est = new Establishment(Fixtures.load("establishment.json"));

        assertThat(est.ownerID).isEqualTo("brand-001");
    }

    @Test
    public void readsOwnerIdWhenOwnerIsPlainId() throws Exception {
        JSONObject json = Fixtures.load("establishment.json");
        json.put("owner", "brand-042");

        Establishment est = new Establishment(json);

        assertThat(est.ownerID).isEqualTo("brand-042");
    }

    @Test
    public void missingOptionalFieldDoesNotDropTheRest() {
        // Many establishments have no website; that must not wipe out the coordinates.
        Establishment est = new Establishment(Fixtures.loadWithout("establishment.json", "website"));

        assertThat(est.getWebsite()).isNull();
        assertThat(est.name).isEqualTo("Café Quito — La Floresta");
        assertThat(est.cover).isEqualTo("/img/est-001/cover.jpg");
        assertThat(est.phone).isEqualTo("+593 2 555 0101");
        assertThat(est.latitude).isWithin(1e-9).of(-0.2105);
        assertThat(est.longitude).isWithin(1e-9).of(-78.4891);
        assertThat(est.ownerID).isEqualTo("brand-001");
    }

    @Test
    public void emptyObjectProducesEmptyEstablishmentWithoutThrowing() {
        Establishment est = new Establishment(new JSONObject());

        assertThat(est.id).isNull();
        assertThat(est.name).isNull();
        assertThat(est.ownerID).isNull();
    }

    @Test
    public void setOwnerLinksBrand() {
        Establishment est = new Establishment(Fixtures.load("establishment.json"));
        Brand brand = new Brand(Fixtures.load("brand.json"));

        est.setOwner(brand);

        assertThat(est.owner).isSameInstanceAs(brand);
    }
}
