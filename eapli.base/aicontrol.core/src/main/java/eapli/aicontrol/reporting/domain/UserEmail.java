package eapli.aicontrol.reporting.domain;

import java.util.Objects;

public final class UserEmail {

    private final String address;

    public UserEmail(final String address) {
        if (address == null || address.isBlank()) {
            throw new IllegalArgumentException("email address is required");
        }
        this.address = address.trim();
    }

    public String address() {
        return address;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof UserEmail that)) {
            return false;
        }
        return Objects.equals(address, that.address);
    }

    @Override
    public int hashCode() {
        return Objects.hash(address);
    }
}
