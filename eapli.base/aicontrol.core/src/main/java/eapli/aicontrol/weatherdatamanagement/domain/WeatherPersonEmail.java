package eapli.aicontrol.weatherdatamanagement.domain;

import java.io.Serializable;
import java.util.Objects;

public class WeatherPersonEmail implements Serializable {
    private final String email;

    public WeatherPersonEmail(final String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("weather person email must not be blank");
        }
        final String normalized = email.trim().toLowerCase();
        final int at = normalized.indexOf('@');
        if (at <= 0 || at == normalized.length() - 1) {
            throw new IllegalArgumentException("weather person email must be valid");
        }
        this.email = normalized;
    }

    public String email() {
        return email;
    }

    @Override
    public boolean equals(final Object o) {
        return this == o || (o instanceof WeatherPersonEmail that && Objects.equals(email, that.email));
    }

    @Override
    public int hashCode() {
        return Objects.hash(email);
    }
}
