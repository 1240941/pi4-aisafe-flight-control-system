package eapli.aicontrol.weatherdatamanagement.application;

import eapli.aicontrol.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aicontrol.usermanagement.domain.AiControlPasswordPolicy;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.aicontrol.usermanagement.domain.UserBuilderHelper;
import eapli.aicontrol.weatherdatamanagement.imports.WeatherImportParser;
import eapli.aicontrol.weatherdatamanagement.imports.WeatherParseOutcome;
import eapli.aicontrol.weatherdatamanagement.repositories.WeatherDataRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.application.UserSession;
import eapli.framework.infrastructure.authz.domain.model.PlainTextEncoder;
import eapli.framework.infrastructure.authz.domain.model.Username;
import eapli.framework.infrastructure.authz.domain.repositories.UserRepository;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BulkImportWeatherDataControllerTest {

    @BeforeAll
    static void configureAuthzRegistryForControllerInstantiation() {
        final UserRepository repoProxy = (UserRepository) java.lang.reflect.Proxy.newProxyInstance(
                UserRepository.class.getClassLoader(),
                new Class<?>[] { UserRepository.class },
                (proxy, method, args) -> {
                    final String name = method.getName();
                    if ("findAll".equals(name) || "allUsers".equals(name) || "activeUsers".equals(name)) {
                        return List.of();
                    }
                    if ("ofIdentity".equals(name) && args != null && args.length == 1 && args[0] instanceof Username) {
                        return Optional.empty();
                    }
                    if ("newTransactionalContext".equals(name) || "buildTransactionalContext".equals(name)) {
                        return mock(TransactionalContext.class);
                    }
                    if (method.getReturnType().equals(Optional.class)) {
                        return Optional.empty();
                    }
                    if (method.getReturnType().equals(boolean.class)) {
                        return false;
                    }
                    if (method.getReturnType().equals(List.class)) {
                        return List.of();
                    }
                    return null;
                });
        AuthzRegistry.configure(repoProxy, new AiControlPasswordPolicy(), new PlainTextEncoder());
    }

    @Test
    void importRequiresWeatherPersonAuthorization() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final WeatherDataRepository weatherRepo = mock(WeatherDataRepository.class);
        final AirControlAreaRepository areaRepo = mock(AirControlAreaRepository.class);
        final WeatherImportParser parser = mock(WeatherImportParser.class);
        final BulkImportWeatherDataController controller =
                new BulkImportWeatherDataController(authz, weatherRepo, areaRepo, parser);

        doThrow(new IllegalStateException("forbidden"))
                .when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.WEATHER_PERSON);

        assertThrows(IllegalStateException.class, () ->
                controller.importBulkWeatherData("HAPPY_WEATHER", Path.of("dummy.csv")));
    }

    @Test
    void importUsesSessionEmailWhenAuthorized() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final WeatherDataRepository weatherRepo = mock(WeatherDataRepository.class);
        final AirControlAreaRepository areaRepo = mock(AirControlAreaRepository.class);
        final WeatherImportParser parser = mock(WeatherImportParser.class);
        final UserSession session = mock(UserSession.class);
        final BulkImportWeatherDataController controller =
                new BulkImportWeatherDataController(authz, weatherRepo, areaRepo, parser);

        final var user = UserBuilderHelper.builder()
                .withUsername("wx")
                .withPassword("Password1")
                .withName("Wx", "Person")
                .withEmail("wx@alsafe.com")
                .withRoles(AiControlRoles.WEATHER_PERSON)
                .build();

        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.WEATHER_PERSON);
        when(authz.session()).thenReturn(Optional.of(session));
        when(session.authenticatedUser()).thenReturn(user);
        when(parser.parse(Path.of("happy.csv")))
                .thenReturn(WeatherParseOutcome.failure(List.of(new ImportIssue(2, 2, "invalid observation_at"))));

        final BulkWeatherImportResult result = controller.importBulkWeatherData("HAPPY_WEATHER", Path.of("happy.csv"));

        assertFalse(result.ok());
        verify(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.WEATHER_PERSON);
    }

    @Test
    void importFailsWhenAuthorizedButNoSession() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final WeatherDataRepository weatherRepo = mock(WeatherDataRepository.class);
        final AirControlAreaRepository areaRepo = mock(AirControlAreaRepository.class);
        final WeatherImportParser parser = mock(WeatherImportParser.class);
        final BulkImportWeatherDataController controller =
                new BulkImportWeatherDataController(authz, weatherRepo, areaRepo, parser);

        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.WEATHER_PERSON);
        when(authz.session()).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class, () ->
                controller.importBulkWeatherData("HAPPY_WEATHER", Path.of("happy.csv")));
    }

    @Test
    void defaultConstructorFailsWithoutPersistenceClasspath() {
        assertThrows(IllegalStateException.class, BulkImportWeatherDataController::new);
    }
}
