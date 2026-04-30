package eapli.aicontrol.usermanagement.application;

import eapli.framework.infrastructure.authz.domain.model.SystemUser;

import java.util.Objects; // classe nao tem o @embeddable dado que a framework ja o tem

public final class BackofficeUserView {
    private final String username;
    private final String email;
    private final String name;
    private final String status;

    private BackofficeUserView(final String username, final String email, final String name, final String status) {
        this.username = username;
        this.email = email;
        this.name = name;
        this.status = status;
    }

    public static BackofficeUserView from(final SystemUser user) {
        Objects.requireNonNull(user, "user must not be null");
        final String userStatus = user.isActive() ? "Enabled" : "Disabled";
        return new BackofficeUserView(
                user.username().toString(),
                user.email().toString(),
                user.name().firstName() + " " + user.name().lastName(),
                userStatus
        );
    }

    public String username() {
        return username;
    }

    public String email() {
        return email;
    }

    public String name() {
        return name;
    }

    public String status() {
        return status;
    }
}
