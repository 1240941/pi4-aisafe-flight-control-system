package eapli.aicontrol.airtransportcompanymanagement.domain;

import jakarta.persistence.Embeddable;

import java.util.Objects;

@Embeddable
public class AirTransportCompanyName {
    private String name;

    protected AirTransportCompanyName() {
        // for ORM
    }

    public AirTransportCompanyName(final String name) {
        this.name = normalize(name, "name");
    }

    public String name() {
        return name;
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
        if (!(o instanceof AirTransportCompanyName that)) {
            return false;
        }
        return name.equals(that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
}