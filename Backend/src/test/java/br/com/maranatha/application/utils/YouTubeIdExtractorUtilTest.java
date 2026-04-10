package br.com.maranatha.application.utils;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class YouTubeIdExtractorUtilTest {

    private static final String ID = "dQw4w9WgXcQ"; // 11 chars, valid, also go check this YT video :)

    // -------------------------
    // Normalization & direct id
    // -------------------------

    @Test
    @DisplayName("Should return null when input is null")
    void shouldReturnNullWhenInputIsNull() {
        // ARRANGE
        String input = null;

        // ACT
        String result = YouTubeIdExtractorUtil.extract(input);

        // ASSERT
        assertNull(result);
    }

    @Test
    @DisplayName("Should return null when input is blank")
    void shouldReturnNullWhenInputIsBlank() {
        // ARRANGE
        String input = "   \n\t  ";

        // ACT
        String result = YouTubeIdExtractorUtil.extract(input);

        // ASSERT
        assertNull(result);
    }

    @Test
    @DisplayName("Should return the same value when input is an exact YouTube id")
    void shouldReturnSameValueWhenExactId() {
        // ARRANGE
        String input = ID;

        // ACT
        String result = YouTubeIdExtractorUtil.extract(input);

        // ASSERT
        assertEquals(ID, result);
    }

    @Test
    @DisplayName("Should return the same value when input is an exact YouTube id with surrounding spaces")
    void shouldTrimAndReturnSameValueWhenExactIdWithSpaces() {
        // ARRANGE
        String input = "   " + ID + "   ";

        // ACT
        String result = YouTubeIdExtractorUtil.extract(input);

        // ASSERT
        assertEquals(ID, result);
    }

    @Test
    @DisplayName("Should return null when input looks like id but length is not 11")
    void shouldReturnNullWhenIdLengthIsInvalid() {
        // ARRANGE
        String tooShort = "dQw4w9WgXc";     // 10
        String tooLong = "dQw4w9WgXcQx";    // 12

        // ACT + ASSERT
        assertDoesNotExtract(tooShort);
        assertDoesNotExtract(tooLong);
    }

    @Test
    @DisplayName("Should return null when input has 11 chars but contains invalid characters")
    void shouldReturnNullWhenIdHasInvalidChars() {
        // ARRANGE
        String invalid = "dQw4w9WgXc!"; // '!' invalid

        // ACT
        String result = YouTubeIdExtractorUtil.extract(invalid);

        // ASSERT
        assertNull(result);
    }

    // -------------------------
    // Multiple URL formats (Parameterized)
    // -------------------------

    @ParameterizedTest(name = "{index} => {0}")
    @MethodSource("shouldExtractFromUrlCases")
    @DisplayName("Should extract id from multiple YouTube URL formats")
    void shouldExtractFromMultipleUrlFormats(String scenario, String input, String expectedId) {
        // ACT
        String result = YouTubeIdExtractorUtil.extract(input);

        // ASSERT
        assertNotNull(result, "Expected non-null id for scenario: " + scenario);
        assertEquals(expectedId, result, "Unexpected id for scenario: " + scenario);
    }

    private static Stream<Arguments> shouldExtractFromUrlCases() {
        return Stream.of(
                // youtube.com watch URLs
                Arguments.of("youtube.com/watch?v=ID", "https://www.youtube.com/watch?v=" + ID, ID),
                Arguments.of("youtube.com/watch?vi=ID", "https://youtube.com/watch?vi=" + ID, ID),
                Arguments.of("youtube.com/watch?video_id=ID", "https://youtube.com/watch?video_id=" + ID, ID),
                Arguments.of("watch with extra params", "https://www.youtube.com/watch?v=" + ID + "&t=42s&feature=youtu.be", ID),
                Arguments.of("watch with fragment", "https://www.youtube.com/watch?v=" + ID + "#t=10", ID),

                // youtu.be short links
                Arguments.of("youtu.be/ID", "https://youtu.be/" + ID, ID),
                Arguments.of("youtu.be/ID with extra path", "https://youtu.be/" + ID + "/something", ID),
                Arguments.of("youtu.be/ID with query", "https://youtu.be/" + ID + "?t=10", ID),

                // Path markers
                Arguments.of("embed", "https://www.youtube.com/embed/" + ID, ID),
                Arguments.of("shorts", "https://www.youtube.com/shorts/" + ID, ID),
                Arguments.of("shorts with share params", "https://www.youtube.com/shorts/" + ID + "?si=abc123", ID),
                Arguments.of("live", "https://www.youtube.com/live/" + ID, ID),
                Arguments.of("/v/ marker", "https://www.youtube.com/v/" + ID, ID),
                Arguments.of("/e/ marker", "https://www.youtube.com/e/" + ID, ID),
                Arguments.of("marker with trailing segments", "https://www.youtube.com/embed/" + ID + "/?autoplay=1", ID),

                // Scheme-less URLs
                Arguments.of("schemeless youtu.be/ID", "youtu.be/" + ID, ID),
                Arguments.of("schemeless youtube watch", "www.youtube.com/watch?v=" + ID, ID)
        );
    }

    // -------------------------
    // Host validation (Parameterized)
    // -------------------------

    @ParameterizedTest(name = "{index} => {0}")
    @MethodSource("hostValidationCases")
    @DisplayName("Should validate host and extract only from allowed YouTube hosts")
    void shouldValidateHostAndExtractAccordingly(String scenario, String input, String expectedIdOrNull) {
        // ACT
        String result = YouTubeIdExtractorUtil.extract(input);

        // ASSERT
        if (expectedIdOrNull == null) {
            assertNull(result, "Expected null for scenario: " + scenario + " but got: " + result);
        } else {
            assertNotNull(result, "Expected non-null id for scenario: " + scenario);
            assertEquals(expectedIdOrNull, result, "Unexpected id for scenario: " + scenario);
        }
    }

    private static Stream<Arguments> hostValidationCases() {
        return Stream.of(
                // Prevent regex fallback by embedding the ID inside a larger token
                Arguments.of("non-youtube host must not extract", "https://example.com/watch?v=x" + ID, null),
                Arguments.of("youtube-nocookie host is allowed", "https://www.youtube-nocookie.com/embed/" + ID, ID),
                Arguments.of("youtube.com subdomain is allowed", "https://m.youtube.com/watch?v=" + ID, ID),
                Arguments.of("youtu.be subdomain is allowed", "https://sub.youtu.be/" + ID, ID)
        );
    }

    // -------------------------
    // Attribution links (u=...)
    // -------------------------

    @Test
    @DisplayName("Should extract id from attribution link u=/watch?v=ID")
    void shouldExtractFromAttributionUPlain() {
        // ARRANGE
        String input = "https://www.youtube.com/attribution_link?a=abc123&u=/watch?v=" + ID + "&feature=share";

        // ACT + ASSERT
        assertExtracts(input, ID);
    }

    @Test
    @DisplayName("Should extract id from attribution link u= percent-encoded /watch?v=ID")
    void shouldExtractFromAttributionUEncoded() {
        // ARRANGE
        String input = "https://www.youtube.com/attribution_link?a=abc123&u=%2Fwatch%3Fv%3D" + ID + "%26feature%3Dshare";

        // ACT + ASSERT
        assertExtracts(input, ID);
    }

    @Test
    @DisplayName("Should prefer direct v parameter over attribution u parameter when both exist")
    void shouldPreferVOverAttributionUWhenBothExist() {
        // ARRANGE
        String anotherId = "oHg5SJYRHA0";
        String input = "https://www.youtube.com/attribution_link?v=" + ID + "&u=%2Fwatch%3Fv%3D" + anotherId;

        // ACT + ASSERT
        assertExtracts(input, ID);
    }

    // -------------------------
    // Percent-encoded / decoded text fallback
    // -------------------------

    @Test
    @DisplayName("Should extract id from percent-encoded full URL string")
    void shouldExtractFromPercentEncodedFullUrl() {
        // ARRANGE
        String encoded = "https%3A%2F%2Fwww.youtube.com%2Fwatch%3Fv%3D" + ID + "%26t%3D10s";

        // ACT + ASSERT
        assertExtracts(encoded, ID);
    }

    @Test
    @DisplayName("Should return null when decode fails and no id exists")
    void shouldReturnNullWhenDecodeFailsAndNoId() {
        // ARRANGE
        String malformed = "%E0%A4%A";

        // ACT + ASSERT
        assertDoesNotExtract(malformed);
    }

    // -------------------------
    // Regex fallback: find id anywhere in text
    // -------------------------

    @Test
    @DisplayName("Should extract id when it appears as a standalone token in text")
    void shouldExtractFromTextContainingId() {
        // ARRANGE
        String input = "Here is the video id: " + ID + " please watch.";

        // ACT + ASSERT
        assertExtracts(input, ID);
    }

    @Test
    @DisplayName("Should extract id when it appears inside a non-youtube URL text (regex fallback)")
    void shouldExtractFromNonYoutubeTextByRegexFallback() {
        // ARRANGE
        String input = "https://example.com/redirect?to=" + ID + "&x=1";

        // ACT + ASSERT
        assertExtracts(input, ID);
    }

    @Test
    @DisplayName("Should not extract when 11-char sequence is part of a longer token (word boundary protection)")
    void shouldNotExtractWhenIdIsInsideLongerToken() {
        // ARRANGE
        String input = "prefix" + ID + "suffix";

        // ACT + ASSERT
        assertDoesNotExtract(input);
    }

    @Test
    @DisplayName("Should extract when boundaries are non [A-Za-z0-9_-] characters")
    void shouldExtractWhenBoundariesAreNonWordChars() {
        // ARRANGE
        String input = "<<<" + ID + ">>>";

        // ACT + ASSERT
        assertExtracts(input, ID);
    }

    @ParameterizedTest(name = "{index} => {0}")
    @MethodSource("shouldNotExtractCases")
    @DisplayName("Should return null for inputs where no valid YouTube id can be extracted")
    void shouldNotExtractWhenNoValidId(String scenario, String input) {
        // ACT
        String result = YouTubeIdExtractorUtil.extract(input);

        // ASSERT
        assertNull(result, "Expected null for scenario: " + scenario + " but got: " + result);
    }

    private static Stream<Arguments> shouldNotExtractCases() {
        return Stream.of(
                Arguments.of("youtube watch URL has no v/vi/video_id param", "https://www.youtube.com/watch?time_continue=10"),
                Arguments.of("attribution u exists but no valid id inside", "https://www.youtube.com/attribution_link?a=abc123&u=%2Fwatch%3Fv%3Dnotvalid"),
                Arguments.of("no valid id anywhere", "No video here: https://www.youtube.com/watch?v=not-valid")
        );
    }

    @Test
    @DisplayName("Should return the first id when multiple ids exist in the text")
    void shouldReturnFirstIdWhenMultipleAppear() {
        // ARRANGE
        String id1 = "dQw4w9WgXcQ";
        String id2 = "oHg5SJYRHA0";
        String input = "First: " + id1 + " then second: " + id2;

        // ACT
        String result = YouTubeIdExtractorUtil.extract(input);

        // ASSERT
        assertEquals(id1, result);
    }

    // -------------------------
    // URI parsing robustness
    // -------------------------

    @Test
    @DisplayName("Should fallback to regex when URI parsing fails")
    void shouldFallbackToRegexWhenUriParsingFails() {
        // ARRANGE
        String input = "youtube.com/watch v=" + ID + " text";

        // ACT + ASSERT
        assertExtracts(input, ID);
    }

    // -------------------------
    // Helpers
    // -------------------------

    private static void assertExtracts(String input, String expectedId) {
        String result = YouTubeIdExtractorUtil.extract(input);
        assertNotNull(result, "Expected non-null id for input: " + input);
        assertEquals(expectedId, result, "Unexpected id for input: " + input);
    }

    private static void assertDoesNotExtract(String input) {
        String result = YouTubeIdExtractorUtil.extract(input);
        assertNull(result, "Expected null id for input: " + input + " but got: " + result);
    }
}
