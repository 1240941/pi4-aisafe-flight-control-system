package eapli.aicontrol.reporting.application;

import eapli.aicontrol.aircontrolareamanagement.application.AirControlAreaRepositoryProvider;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.util.Objects;

@UseCaseController
public class GenerateMonthlyStatisticsReportController {

    private final AuthorizationService authz;
    private final GenerateMonthlyStatisticsReportService service;

    public GenerateMonthlyStatisticsReportController() {
        this(AuthzRegistry.authorizationService(),
                new GenerateMonthlyStatisticsReportService(
                        MonthlyStatisticsRepositoryProvider.get(),
                        AirControlAreaRepositoryProvider.get()));
    }

    GenerateMonthlyStatisticsReportController(final AuthorizationService authz,
                                              final GenerateMonthlyStatisticsReportService service) {
        this.authz = Objects.requireNonNull(authz, "authz must not be null");
        this.service = Objects.requireNonNull(service, "service must not be null");
    }

    public String generate(final String areaCode, final int year, final int month) {
        authz.ensureAuthenticatedUserHasAnyOf(AiControlRoles.FLIGHT_CONTROL_OPERATOR);
        return service.generate(areaCode, year, month, currentUserEmail());
    }

    private String currentUserEmail() {
        return authz.session()
                .orElseThrow(() -> new IllegalStateException("No active session"))
                .authenticatedUser()
                .email()
                .toString();
    }
}
