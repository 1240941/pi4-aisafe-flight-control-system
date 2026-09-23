package eapli.aicontrol.collaboratormanagement.domain;

import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class CustomerRef implements Serializable {
    private String value;
    protected CustomerRef() {}
    public CustomerRef(final String value) { this.value = normalize(value, "value"); }
    private static String normalize(final String value, final String field) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException(field + " must not be blank");
        return value.trim();
    }
    public String value() { return value; }
    @Override public boolean equals(final Object o) { return this == o || (o instanceof CustomerRef that && Objects.equals(value, that.value)); }
    @Override public int hashCode() { return Objects.hash(value); }
}
