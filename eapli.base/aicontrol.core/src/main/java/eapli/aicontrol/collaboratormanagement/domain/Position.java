package eapli.aicontrol.collaboratormanagement.domain;

import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class Position implements Serializable {
    private String name;
    protected Position() {}
    public Position(final String name) { this.name = normalize(name, "name"); }
    private static String normalize(final String value, final String field) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException(field + " must not be blank");
        return value.trim();
    }
    public String name() { return name; }
    @Override public boolean equals(final Object o) { return this == o || (o instanceof Position that && Objects.equals(name, that.name)); }
    @Override public int hashCode() { return Objects.hash(name); }
}
