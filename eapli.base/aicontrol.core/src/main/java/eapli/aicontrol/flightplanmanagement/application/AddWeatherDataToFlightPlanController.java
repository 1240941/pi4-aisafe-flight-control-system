package eapli.aicontrol.flightplanmanagement.application;

import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightroutemanagement.application.LoggingRemoteAccessAuditLog;
import eapli.aicontrol.flightroutemanagement.application.RemoteAccessAuditLog;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepositoryProvider;
import eapli.aicontrol.weatherdatamanagement.application.WeatherDataRepositoryProvider;
import eapli.aicontrol.aircontrolareamanagement.application.AirControlAreaRepositoryProvider;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.time.LocalDateTime;
import java.util.Objects;

@UseCaseController
public class AddWeatherDataToFlightPlanController {

    private static final String OPERATION = "addWeatherDataToFlightPlan";

    private final AuthorizationService authz;
    private final AddWeatherDataToFlightPlanService service;
    private final RemoteAccessAuditLog auditLog;

    public AddWeatherDataToFlightPlanController() {
        this(
                AuthzRegistry.authorizationService(),
                new AddWeatherDataToFlightPlanService(
                        FlightPlanRepositoryProvider.get(),
                        WeatherDataRepositoryProvider.get(),
                        AirControlAreaRepositoryProvider.get(),
                        DomainUserRepositoryProvider.get()),
                new LoggingRemoteAccessAuditLog());
    }

    AddWeatherDataToFlightPlanController(final AuthorizationService authz,
                                         final AddWeatherDataToFlightPlanService service,
                                         final RemoteAccessAuditLog auditLog) {
        this.authz = Objects.requireNonNull(authz, "authz must not be null");
        this.service = Objects.requireNonNull(service, "service must not be null");
        this.auditLog = Objects.requireNonNull(auditLog, "auditLog must not be null");
    }

    public FlightPlan addWeatherByReference(final String flightDesignator, final long weatherDataId) {
        authz.ensureAuthenticatedUserHasAnyOf(AiControlRoles.PILOT);
        final String email = currentUserEmail();
        auditLog.logRemoteRequest(email, OPERATION,
                "designator=" + flightDesignator + ", weatherDataId=" + weatherDataId);
        return service.addWeatherByReference(flightDesignator, weatherDataId, email);
    }

    public FlightPlan addWeatherInline(final String flightDesignator,
                                       final String areaCode,
                                       final LocalDateTime observationDateTime,
                                       final double windDirection,
                                       final double windSpeed) {
        authz.ensureAuthenticatedUserHasAnyOf(AiControlRoles.PILOT);
        final String email = currentUserEmail();
        auditLog.logRemoteRequest(email, OPERATION,
                "designator=" + flightDesignator + ", area=" + areaCode + ", at=" + observationDateTime);
        return service.addWeatherInline(
                flightDesignator, areaCode, observationDateTime, windDirection, windSpeed, email);
    }

    private String currentUserEmail() {
        return authz.session()
                .orElseThrow(() -> new IllegalStateException("No active session"))
                .authenticatedUser()
                .email()
                .toString();
    }
}
