package com.boomarkt.app;

import static com.google.common.truth.Truth.assertThat;

import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public class ProductTest {

    @Test
    public void parsesAllFieldsFromApiResponse() {
        Product product = new Product(Fixtures.load("product.json"));

        assertThat(product.id).isEqualTo("prod-001");
        assertThat(product.ownerID).isEqualTo("brand-001");
        assertThat(product.name).isEqualTo("Cold Brew");
        assertThat(product.description).isEqualTo("18-hour steeped cold brew.");
        assertThat(product.price).isEqualTo("3.50");
        assertThat(product.cover).isEqualTo("/img/prod-001/cover.jpg");
    }

    @Test
    public void numericPriceIsFormattedWithTwoDecimals() throws Exception {
        // boomarkt-api stores prices as numbers, e.g. "price": 3.5
        JSONObject json = Fixtures.load("product.json");
        json.put("price", 3.5);
        assertThat(new Product(json).price).isEqualTo("3.50");

        json.put("price", 89);
        assertThat(new Product(json).price).isEqualTo("89.00");
    }

    @Test
    public void nullPriceFallsBackToZero() throws Exception {
        // The API sends "price": null for free items; the UI renders "$ " + price.
        JSONObject json = Fixtures.load("product.json");
        json.put("price", JSONObject.NULL);

        assertThat(new Product(json).price).isEqualTo("0.00");
    }

    @Test
    public void missingPriceFallsBackToZero() {
        Product product = new Product(Fixtures.loadWithout("product.json", "price"));

        assertThat(product.price).isEqualTo("0.00");
    }

    @Test
    public void missingOptionalFieldsAreNull() {
        Product product = new Product(Fixtures.loadWithout("product.json", "description", "cover"));

        assertThat(product.name).isEqualTo("Cold Brew");
        assertThat(product.description).isNull();
        assertThat(product.cover).isNull();
    }

    @Test
    public void setOwnerLinksBrand() {
        Product product = new Product(Fixtures.load("product.json"));
        Brand brand = new Brand(Fixtures.load("brand.json"));

        product.setOwner(brand);

        assertThat(product.getOwner()).isSameInstanceAs(brand);
    }
}
