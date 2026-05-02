package eapli.aicontrol.collaboratormanagement.domain;

import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class UserEmail implements Serializable {
    private String address;
    protected UserEmail() {}
    public UserEmail(final String address) { this.address = normalize(address, "address"); }
    private static String normalize(final String value, final String field) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException(field + " must not be blank");
        return value.trim();
    }
    public String address() { return address; }
    @Override public boolean equals(final Object o) { return this == o || (o instanceof UserEmail that && Objects.equals(address, that.address)); }
    @Override public int hashCode() { return Objects.hash(address); }
}
