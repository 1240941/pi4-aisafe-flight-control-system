package eapli.aicontrol.usermanagement.application;

import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.application.UserManagementService;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;

@UseCaseController
public class DisableEnableUserController {
    private final AuthorizationService authz = AuthzRegistry.authorizationService();
    private final UserManagementService userSvc = AuthzRegistry.userService();

    public SystemUser disableUser(final SystemUser user) {
        authz.ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);
        return userSvc.deactivateUser(user);
    }

    public SystemUser enableUser(final SystemUser user) {
        authz.ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);
        return userSvc.activateUser(user);
    }
}
