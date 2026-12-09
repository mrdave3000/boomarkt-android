package com.boomarkt.app;

import static com.google.common.truth.Truth.assertThat;

import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public class BrandTest {

    @Test
    public void parsesProfileFields() {
        Brand brand = new Brand(Fixtures.load("brand.json"));

        assertThat(brand.id).isEqualTo("brand-001");
        assertThat(brand.brand).isEqualTo("Café Quito");
        assertThat(brand.category).isEqualTo("cat-coffee");
        assertThat(brand.email).isEqualTo("hola@cafequito.example");
        assertThat(brand.cover).isEqualTo("/img/brand-001/cover.jpg");
        assertThat(brand.avatar).isEqualTo("/img/brand-001/avatar.jpg");
        assertThat(brand.website).isEqualTo("cafequito.example");
        assertThat(brand.phone).isEqualTo("+593 2 555 0100");
        assertThat(brand.about).isEqualTo("Specialty coffee roasted in the Andes.");
    }

    @Test
    public void collectsChildIdsFromEmbeddedArrays() {
        Brand brand = new Brand(Fixtures.load("brand.json"));

        assertThat(brand.establishments).containsExactly("est-001", "est-002").inOrder();
        assertThat(brand.products).containsExactly("prod-001");
        assertThat(brand.cupons).containsExactly("cup-001", "cup-002", "cup-003").inOrder();
        assertThat(brand.events).containsExactly("evt-001");
    }

    @Test
    public void childListsAreEmptyNotNullWhenMissing() {
        Brand brand = new Brand(Fixtures.loadWithout("brand.json",
                "establishments", "products", "cupons", "events"));

        assertThat(brand.establishments).isEmpty();
        assertThat(brand.products).isEmpty();
        assertThat(brand.cupons).isEmpty();
        assertThat(brand.events).isEmpty();
    }

    @Test
    public void missingOptionalFieldsAreNull() {
        Brand brand = new Brand(Fixtures.loadWithout("brand.json", "email", "website", "about"));

        assertThat(brand.brand).isEqualTo("Café Quito");
        assertThat(brand.email).isNull();
        assertThat(brand.website).isNull();
        assertThat(brand.about).isNull();
    }

    @Test
    public void brandsArePremiumByDefault() {
        assertThat(new Brand(new JSONObject()).premium).isTrue();
    }

    @Test
    public void updateSelfOverwritesChangedFieldsAndReturnsSameInstance() throws Exception {
        Brand brand = new Brand(Fixtures.load("brand.json"));
        JSONObject update = Fixtures.load("brand.json");
        update.put("about", "Now with pastries.");
        update.put("phone", "+593 2 555 0199");

        Brand result = brand.updateSelf(update);

        assertThat(result).isSameInstanceAs(brand);
        assertThat(brand.about).isEqualTo("Now with pastries.");
        assertThat(brand.phone).isEqualTo("+593 2 555 0199");
    }

    @Test
    public void updateSelfDoesNotDuplicateChildIds() {
        Brand brand = new Brand(Fixtures.load("brand.json"));

        brand.updateSelf(Fixtures.load("brand.json"));

        assertThat(brand.establishments).containsExactly("est-001", "est-002").inOrder();
        assertThat(brand.cupons).hasSize(3);
    }
}
