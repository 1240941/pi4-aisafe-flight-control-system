package eapli.aicontrol.flightroutemanagement.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Locale;
import java.util.Objects;

@Embeddable
public class RouteName {

    @Column(name = "route_name", nullable = false, length = 8)
    private String name;

    protected RouteName() {
        // for ORM
    }

    public RouteName(final String name) {
        this.name = normalize(name);
    }

    private static String normalize(final String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("route name is required");
        }
        return value.trim().toUpperCase(Locale.ROOT);
    }

    public String name() {
        return name;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RouteName that)) {
            return false;
        }
        return Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
}
