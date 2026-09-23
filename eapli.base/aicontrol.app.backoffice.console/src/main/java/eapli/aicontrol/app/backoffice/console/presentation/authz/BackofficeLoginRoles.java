package eapli.aicontrol.app.backoffice.console.presentation.authz;

import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.framework.infrastructure.authz.domain.model.Role;

/**
 * Roles that may sign in to the backoffice console.
 */
public final class BackofficeLoginRoles {
    public static final Role[] ALL = {
            AiControlRoles.ADMIN,
            AiControlRoles.BACKOFFICE_OPERATOR,
            AiControlRoles.WEATHER_PERSON,
            AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR,
            AiControlRoles.PILOT,
            AiControlRoles.FLIGHT_CONTROL_OPERATOR
    };

    private BackofficeLoginRoles() {
    }
}
