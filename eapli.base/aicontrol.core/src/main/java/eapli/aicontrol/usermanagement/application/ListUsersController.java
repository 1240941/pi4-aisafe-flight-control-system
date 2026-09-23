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
public class ListUsersController {
    private final AuthorizationService authz = AuthzRegistry.authorizationService();
    private final UserManagementService userSvc = AuthzRegistry.userService();

    public Iterable<SystemUser> allUsers() {
        authz.ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);
        return userSvc.allUsers();
    }

    public Iterable<BackofficeUserView> allUsersView() {
        authz.ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);

        final List<BackofficeUserView> users = new ArrayList<>();
        for (final SystemUser user : userSvc.allUsers()) {
            users.add(BackofficeUserView.from(user));
        }
        return users;
    }
}
