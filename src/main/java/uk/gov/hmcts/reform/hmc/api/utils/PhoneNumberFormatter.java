package uk.gov.hmcts.reform.hmc.api.utils;

import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.PhoneNumberUtil;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.apache.commons.lang3.StringUtils.replaceChars;

public final class PhoneNumberFormatter {

    private static final PhoneNumberUtil PHONE_NUMBERS = PhoneNumberUtil.getInstance();
    private static final Pattern WHITESPACE = Pattern.compile("\\s+", Pattern.UNICODE_CHARACTER_CLASS);
    private static final Pattern TRAILING_COUNTRY_CODE = Pattern.compile("^([0-9]+)(\\+[1-9][0-9]{0,2})$");
    private static final Pattern INTERNATIONAL_NUMBER = Pattern.compile("^\\+[1-9][0-9]+$");
    private static final String PRESENTATION_CHARACTERS = "\\.[]{}()<>*-=!?^$|";

    private PhoneNumberFormatter() {
    }

    /**
     * Normalizes phone numbers for HMC without assuming a country for national numbers.
     */
    public static String formatPhoneNumber(String phoneNumber) {
        if (phoneNumber == null) {
            return null;
        }

        String normalized = replaceChars(
            WHITESPACE.matcher(phoneNumber).replaceAll(""), PRESENTATION_CHARACTERS, ""
        );
        Matcher countryCode = TRAILING_COUNTRY_CODE.matcher(normalized);
        String international = countryCode.matches() ? countryCode.group(2) + countryCode.group(1) : normalized;

        if (!INTERNATIONAL_NUMBER.matcher(international).matches()) {
            return normalized;
        }

        try {
            return PHONE_NUMBERS.format(
                PHONE_NUMBERS.parse(international, null), PhoneNumberUtil.PhoneNumberFormat.E164
            );
        } catch (NumberParseException exception) {
            // Leave unsupported numbers for HMC's existing validation.
            return normalized;
        }
    }
}
