package eapli.aicontrol.usermanagement.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class PhoneNumber implements Serializable {
    private static final long serialVersionUID = 1L;

    @Column(nullable = false, length = 32)
    private String number;

    protected PhoneNumber() {
        // for ORM
    }

    public PhoneNumber(final String number) {
        if (number == null || number.isBlank()) {
            throw new IllegalArgumentException("Phone number is required");
        }
        final String trimmed = number.trim();
        if (!trimmed.matches("^\\+?[0-9()\\-\\s]+$")) {
            throw new IllegalArgumentException("Phone number contains invalid characters");
        }
        final boolean hasPlusPrefix = trimmed.startsWith("+");
        final String digits = trimmed.replaceAll("[^0-9]", "");
        if (digits.length() < 7 || digits.length() > 15) {
            throw new IllegalArgumentException("Phone number must contain between 7 and 15 digits");
        }
        this.number = hasPlusPrefix ? "+" + digits : digits;
    }

    public String number() {
        return number;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PhoneNumber phoneNumber)) {
            return false;
        }
        return Objects.equals(number, phoneNumber.number);
    }

    @Override
    public int hashCode() {
        return Objects.hash(number);
    }

    @Override
    public String toString() {
        return "PhoneNumber[number=" + number + "]";
    }
}
