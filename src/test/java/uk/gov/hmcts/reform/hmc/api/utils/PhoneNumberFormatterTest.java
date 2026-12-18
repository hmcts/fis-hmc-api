package uk.gov.hmcts.reform.hmc.api.utils;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class PhoneNumberFormatterTest {

    @ParameterizedTest(name = "{0} -> {1}")
    @MethodSource("phoneNumbers")
    void shouldNormalizePhoneNumbers(String input, String expected) {
        assertThat(PhoneNumberFormatter.formatPhoneNumber(input)).isEqualTo(expected);
    }

    private static Stream<Arguments> phoneNumbers() {
        return Stream.of(
            Arguments.of(null, null),
            Arguments.of("", ""),
            Arguments.of(" \t\n", ""),
            Arguments.of("0161 123 1234", "01611231234"),
            Arguments.of("(0161) 123-1234", "01611231234"),
            Arguments.of("[0161].123-1234", "01611231234"),
            Arguments.of("0161 123 1234 (+44)", "+441611231234"),
            Arguments.of("0161 123 1234 +44", "+441611231234"),
            Arguments.of("\t0161\u00A0123\u202F1234\n(+44)\r", "+441611231234"),
            Arguments.of("+44 (0)161 123 1234", "+441611231234"),
            Arguments.of("+441611231234", "+441611231234"),
            Arguments.of("202 555 0123 (+1)", "+12025550123"),
            Arguments.of("087 123 4567 (+353)", "+353871234567"),
            Arguments.of("050 123 4567 (+971)", "+971501234567"),
            Arguments.of("8 (912) 345-67-89 (+7)", "+79123456789"),
            Arguments.of("02 3661 8300 (+39)", "+390236618300"),
            Arguments.of("+39 02 3661 8300", "+390236618300"),
            Arguments.of("(044) 9772047123", "0449772047123"),
            Arguments.of("0044 161 123 1234", "00441611231234"),
            Arguments.of("1234567", "1234567"),
            Arguments.of("1234567 (+999)", "1234567+999"),
            Arguments.of("+999 1234567", "+9991234567"),
            Arguments.of("+44", "+44"),
            Arguments.of("CALL ME", "CALLME"),
            Arguments.of("+44 CALL ME", "+44CALLME"),
            Arguments.of("0161 123 1234 ext 99", "01611231234ext99"),
            Arguments.of("0161 123 1234 +44 +44", "01611231234+44+44")
        );
    }
}
