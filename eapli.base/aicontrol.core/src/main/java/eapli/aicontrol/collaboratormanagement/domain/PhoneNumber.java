package eapli.aicontrol.collaboratormanagement.domain;

import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class PhoneNumber implements Serializable {
    private String number;
    protected PhoneNumber() {}
    public PhoneNumber(final String number) { this.number = normalize(number, "number"); }
    private static String normalize(final String value, final String field) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException(field + " must not be blank");
        return value.trim();
    }
    public String number() { return number; }
    @Override public boolean equals(final Object o) { return this == o || (o instanceof PhoneNumber that && Objects.equals(number, that.number)); }
    @Override public int hashCode() { return Objects.hash(number); }
}
