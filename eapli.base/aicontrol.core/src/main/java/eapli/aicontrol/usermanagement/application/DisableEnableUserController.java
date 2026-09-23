package eapli.aicontrol.usermanagement.application;

import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.application.UserManagementService;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;

import java.util.ArrayList;
import java.util.List;

@UseCaseController
public class DisableEnableUserController {
    private final AuthorizationService authz = AuthzRegistry.authorizationService();
    private final UserManagementService userSvc = AuthzRegistry.userService();

    public Iterable<SystemUser> activeUsers() {
        authz.ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);
        return userSvc.activeUsers();
    }

    public Iterable<SystemUser> inactiveUsers() {
        authz.ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);
        final List<SystemUser> inactive = new ArrayList<>();
        for (final SystemUser user : userSvc.allUsers()) {
            if (!user.isActive()) {
                inactive.add(user);
            }
        }
        return inactive;
    }

    public SystemUser disableUser(final SystemUser user) {
        authz.ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);
        return userSvc.deactivateUser(user);
    }

    public SystemUser enableUser(final SystemUser user) {
        authz.ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);
        return userSvc.activateUser(user);
    }
}
