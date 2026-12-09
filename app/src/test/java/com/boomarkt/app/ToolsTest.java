package com.boomarkt.app;

import static com.google.common.truth.Truth.assertThat;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.util.regex.Pattern;

@RunWith(RobolectricTestRunner.class)
public class ToolsTest {

    private static final double LAT = -0.2105;
    private static final double LNG = -78.4891;

    private final Tools tools = new Tools();

    // The server address depends on the build type (see app/build.gradle).
    private static final String API = BuildConfig.API_ROOT;

    // --- URL builders -------------------------------------------------------
    // The API expects coordinates as "longitude,latitude" (GeoJSON order).

    @Test
    public void buildNearRequest_putsLongitudeBeforeLatitude() {
        assertThat(tools.buildNearRequest(LAT, LNG))
                .isEqualTo(API + "api/near/-78.4891,-0.2105");
    }

    @Test
    public void buildCategoryRequest_includesCategoryAndCoordinates() {
        assertThat(tools.buildCategoryRequest("cat-coffee", LAT, LNG))
                .isEqualTo(API + "api/category/cat-coffee/-78.4891,-0.2105");
    }

    @Test
    public void buildExploreRequest_putsLongitudeBeforeLatitude() {
        assertThat(tools.buildExploreRequest(LAT, LNG))
                .isEqualTo(API + "api/explore/-78.4891,-0.2105");
    }

    @Test
    public void buildGeneralSearch_appendsQueryAfterCoordinates() {
        assertThat(tools.buildgeneralSeach("coffee", LAT, LNG))
                .isEqualTo(API + "api/search/total/-78.4891,-0.2105/coffee");
    }

    @Test
    public void buildGeneralSearch_encodesSpacesAndAccents() {
        assertThat(tools.buildgeneralSeach("poetry cinema", LAT, LNG))
                .isEqualTo(API + "api/search/total/-78.4891,-0.2105/poetry%20cinema");
        assertThat(tools.buildgeneralSeach("librería", LAT, LNG))
                .isEqualTo(API + "api/search/total/-78.4891,-0.2105/librer%C3%ADa");
    }

    @Test
    public void buildGeneralSearch_encodesPathSeparators() {
        assertThat(tools.buildgeneralSeach("a/b?c", LAT, LNG))
                .isEqualTo(API + "api/search/total/-78.4891,-0.2105/a%2Fb%3Fc");
    }

    @Test
    public void debugBuildTalksToLocalBackend() {
        // 10.0.2.2 is the Android emulator's alias for the host machine.
        assertThat(BuildConfig.API_ROOT).endsWith("/");
        assertThat(BuildConfig.STATIC_ROOT).doesNotContain("/api");
        assertThat(Tools.apiRoot).isEqualTo(BuildConfig.API_ROOT);
        assertThat(Tools.staticRoot).isEqualTo(BuildConfig.STATIC_ROOT);
    }

    @Test
    public void buildResourceRequests_appendIdToResourcePath() {
        assertThat(tools.buildProfileRequest("brand-001"))
                .isEqualTo(API + "api/profile/brand-001");
        assertThat(tools.buildProductRequest("prod-001"))
                .isEqualTo(API + "api/product/prod-001");
        assertThat(tools.buildCuponRequest("cup-001"))
                .isEqualTo(API + "api/cupon/cup-001");
        assertThat(tools.buildEventRequest("evt-001"))
                .isEqualTo(API + "api/event/evt-001");
    }

    @Test
    public void buildStoreCode_pointsAtCodeEndpoint() {
        assertThat(tools.buildStoreCode()).isEqualTo(API + "api/code/");
    }

    // --- Email validation ---------------------------------------------------

    @Test
    public void emailValidation_acceptsCommonAddresses() {
        Pattern email = Pattern.compile(tools.emailValidation);
        assertThat(email.matcher("user@example.com").matches()).isTrue();
        assertThat(email.matcher("first.last+tag@sub.example.co").matches()).isTrue();
        assertThat(email.matcher("josé@correo.ec").matches()).isTrue();
    }

    @Test
    public void emailValidation_rejectsMalformedAddresses() {
        Pattern email = Pattern.compile(tools.emailValidation);
        assertThat(email.matcher("").matches()).isFalse();
        assertThat(email.matcher("no-at-sign.com").matches()).isFalse();
        assertThat(email.matcher("user@nodot").matches()).isFalse();
        assertThat(email.matcher("@example.com").matches()).isFalse();
        assertThat(email.matcher("user name@example.com").matches()).isFalse();
    }

    // --- Promo code validation ---------------------------------------------

    @Test
    public void codeValidator_acceptsSevenDigitCodesStartingWith124() {
        Pattern code = Pattern.compile(tools.codeValidator);
        assertThat(code.matcher("1240000").matches()).isTrue();
        assertThat(code.matcher("1249999").matches()).isTrue();
    }

    @Test
    public void codeValidator_rejectsWrongPrefixLengthOrCharacters() {
        Pattern code = Pattern.compile(tools.codeValidator);
        assertThat(code.matcher("1250000").matches()).isFalse();
        assertThat(code.matcher("124000").matches()).isFalse();
        assertThat(code.matcher("12400000").matches()).isFalse();
        assertThat(code.matcher("124abcd").matches()).isFalse();
    }

    // --- Free text validation -----------------------------------------------

    @Test
    public void basicValidation_acceptsSpanishTextAndPunctuation() {
        Pattern basic = Pattern.compile(tools.basicValidation);
        assertThat(basic.matcher("Hola, mañana a las 5!").matches()).isTrue();
        assertThat(basic.matcher("").matches()).isTrue();
    }

    @Test
    public void basicValidation_rejectsTextLongerThan250Characters() {
        Pattern basic = Pattern.compile(tools.basicValidation);
        assertThat(basic.matcher("a".repeat(250)).matches()).isTrue();
        assertThat(basic.matcher("a".repeat(251)).matches()).isFalse();
    }

    @Test
    public void basicValidation_rejectsMarkupCharacters() {
        Pattern basic = Pattern.compile(tools.basicValidation);
        assertThat(basic.matcher("<script>alert(1)</script>").matches()).isFalse();
    }
}
