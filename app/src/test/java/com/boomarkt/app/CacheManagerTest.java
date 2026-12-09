package com.boomarkt.app;

import static com.google.common.truth.Truth.assertThat;

import androidx.test.core.app.ApplicationProvider;

import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public class CacheManagerTest {

    private cacheManager cache;

    @Before
    public void setUp() {
        cache = new cacheManager(ApplicationProvider.getApplicationContext());
    }

    @After
    public void tearDown() {
        cache.pauseRequestes();
    }

    // --- Establishments -----------------------------------------------------

    @Test
    public void establishmentIsCachedById() {
        Establishment first = cache.checkForEstablishmentInCache(Fixtures.load("establishment.json"));
        Establishment second = cache.checkForEstablishmentInCache(Fixtures.load("establishment.json"));

        assertThat(second).isSameInstanceAs(first);
        assertThat(cache.estCache.get("est-001")).isSameInstanceAs(first);
    }

    @Test
    public void establishmentWithEmbeddedOwnerCachesTheBrand() {
        cache.checkForEstablishmentInCache(Fixtures.load("establishment.json"));

        Brand owner = cache.brandCache.get("brand-001");
        assertThat(owner).isNotNull();
        assertThat(owner.brand).isEqualTo("Café Quito");
    }

    @Test
    public void existingBrandIsNotReplaced() {
        Brand existing = new Brand(Fixtures.load("brand.json"));
        cache.brandCache.put("brand-001", existing);

        cache.checkForEstablishmentInCache(Fixtures.load("establishment.json"));

        assertThat(cache.brandCache.get("brand-001")).isSameInstanceAs(existing);
    }

    // --- Products / coupons / events ----------------------------------------

    @Test
    public void productIsCachedById() {
        Product first = cache.findProductInCache(Fixtures.load("product.json"));
        Product second = cache.findProductInCache(Fixtures.load("product.json"));

        assertThat(second).isSameInstanceAs(first);
    }

    @Test
    public void cuponIsCachedById() {
        Cupon first = cache.findCuponInCache(Fixtures.load("cupon.json"));
        Cupon second = cache.findCuponInCache(Fixtures.load("cupon.json"));

        assertThat(second).isSameInstanceAs(first);
    }

    @Test
    public void eventIsCachedById() {
        Event first = cache.findEventInCache(Fixtures.load("event.json"));
        Event second = cache.findEventInCache(Fixtures.load("event.json"));

        assertThat(second).isSameInstanceAs(first);
    }

    @Test
    public void differentIdsAreCachedSeparately() throws Exception {
        JSONObject other = Fixtures.load("product.json");
        other.put("_id", "prod-002");

        Product a = cache.findProductInCache(Fixtures.load("product.json"));
        Product b = cache.findProductInCache(other);

        assertThat(b).isNotSameInstanceAs(a);
        assertThat(b.id).isEqualTo("prod-002");
    }

    // --- Malformed payloads -------------------------------------------------
    // A record without "_id" must not crash the app (LruCache rejects null keys).

    @Test
    public void establishmentWithoutIdIsReturnedButNotCached() {
        Establishment est = cache.checkForEstablishmentInCache(
                Fixtures.loadWithout("establishment.json", "_id"));

        assertThat(est).isNotNull();
        assertThat(est.name).isEqualTo("Café Quito — La Floresta");
        assertThat(cache.estCache.size()).isEqualTo(0);
    }

    @Test
    public void productWithoutIdIsReturnedButNotCached() {
        Product product = cache.findProductInCache(Fixtures.loadWithout("product.json", "_id"));

        assertThat(product).isNotNull();
        assertThat(product.name).isEqualTo("Cold Brew");
        assertThat(cache.productCache.size()).isEqualTo(0);
    }

    @Test
    public void cuponWithoutIdIsReturnedButNotCached() {
        Cupon cupon = cache.findCuponInCache(Fixtures.loadWithout("cupon.json", "_id"));

        assertThat(cupon).isNotNull();
        assertThat(cache.cuponCache.size()).isEqualTo(0);
    }

    @Test
    public void eventWithoutIdIsReturnedButNotCached() {
        Event event = cache.findEventInCache(Fixtures.loadWithout("event.json", "_id"));

        assertThat(event).isNotNull();
        assertThat(cache.eventCache.size()).isEqualTo(0);
    }
}
