package eapli.aicontrol.usermanagement.domain;

import eapli.aicontrol.Application;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;

@Embeddable
public class UserEmail implements Serializable {
    private static final long serialVersionUID = 1L;

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Set<String> DEFAULT_ALLOWED_DOMAINS = Set.of("aicontrol.local", "alsafe.com");

    @Column(nullable = false, length = 255)
    private String address;

    protected UserEmail() {
        // for ORM
    }

    public UserEmail(final String address) {
        if (address == null || address.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        final String normalized = address.trim().toLowerCase(Locale.ROOT);
        if (!EMAIL_PATTERN.matcher(normalized).matches()) {
            throw new IllegalArgumentException("Email format is invalid");
        }
        final int at = normalized.lastIndexOf('@');
        final String domain = normalized.substring(at + 1);
        if (!allowedDomains().contains(domain)) {
            throw new IllegalArgumentException("Email domain is not allowed");
        }
        this.address = normalized;
    }

    public String address() {
        return address;
    }

    private static Set<String> allowedDomains() {
        try {
            return Application.settings().getAllowedEmailDomains();
        } catch (final Exception ex) {
            return DEFAULT_ALLOWED_DOMAINS;
        }
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof UserEmail userEmail)) {
            return false;
        }
        return Objects.equals(address, userEmail.address);
    }

    @Override
    public int hashCode() {
        return Objects.hash(address);
    }

    @Override
    public String toString() {
        return "UserEmail[address=" + address + "]";
    }
}
