package eapli.aicontrol.usermanagement.domain;

import eapli.framework.infrastructure.authz.domain.model.Role;

/**
 * Central place to define project roles.
 * Keep this class small and add new roles as your team implements new modules.
 */
public final class AiControlRoles {
    public static final Role ADMIN = Role.valueOf("ADMIN");
    public static final Role BACKOFFICE_OPERATOR = Role.valueOf("BACKOFFICE_OPERATOR");
    public static final Role WEATHER_PERSON = Role.valueOf("WEATHER_PERSON");
    public static final Role FLIGHT_CONTROL_OPERATOR = Role.valueOf("FLIGHT_CONTROL_OPERATOR");
    public static final Role AIR_TRANSPORT_COMPANY_COLLABORATOR = Role.valueOf("AIR_TRANSPORT_COMPANY_COLLABORATOR");
    public static final Role AIR_CONTROL_AREA_COLLABORATOR = Role.valueOf("AIR_CONTROL_AREA_COLLABORATOR");
    public static final Role PILOT = Role.valueOf("PILOT");

    private AiControlRoles() {
        // utility class
    }
}
