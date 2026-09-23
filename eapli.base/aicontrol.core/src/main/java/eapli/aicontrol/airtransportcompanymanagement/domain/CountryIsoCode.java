package eapli.aicontrol.airtransportcompanymanagement.domain;

import jakarta.persistence.Embeddable;

import java.util.Locale;
import java.util.Objects;

@Embeddable
public class CountryIsoCode {
    private String code;

    protected CountryIsoCode() {
        // for ORM
    }

    public CountryIsoCode(final String code) {
        final String normalized = normalize(code, "countryIsoCode");
        if (normalized.length() != 2) {
            throw new IllegalArgumentException("countryIsoCode must have 2 characters");
        }
        this.code = normalized.toUpperCase(Locale.ROOT);
    }

    public String code() {
        return code;
    }

    private static String normalize(final String value, final String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CountryIsoCode that)) {
            return false;
        }
        return code.equals(that.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }
}