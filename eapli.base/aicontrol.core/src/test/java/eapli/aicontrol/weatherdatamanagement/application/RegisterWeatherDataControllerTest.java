package eapli.aicontrol.weatherdatamanagement.application;

import eapli.aicontrol.aircontrolareamanagement.domain.AirControlArea;
import eapli.aicontrol.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aicontrol.usermanagement.domain.AiControlPasswordPolicy;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.aicontrol.usermanagement.domain.UserBuilderHelper;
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

import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RegisterWeatherDataControllerTest {

    @BeforeAll
    static void configureAuthzRegistryForControllerInstantiation() {
        final UserRepository repoProxy = (UserRepository) Proxy.newProxyInstance(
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
    void registerRequiresWeatherPersonAuthorization() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final WeatherDataRepository weatherRepo = mock(WeatherDataRepository.class);
        final AirControlAreaRepository areaRepo = mock(AirControlAreaRepository.class);
        final RegisterWeatherDataController controller = new RegisterWeatherDataController(authz, weatherRepo, areaRepo);

        doThrow(new IllegalStateException("forbidden"))
                .when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.WEATHER_PERSON);

        assertThrows(IllegalStateException.class, () -> controller.registerWeatherData(
                "PT_NORTH", LocalDateTime.now(), 10, 5));
    }

    @Test
    void registerDelegatesWhenAuthorizedWithSession() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final WeatherDataRepository weatherRepo = mock(WeatherDataRepository.class);
        final AirControlAreaRepository areaRepo = mock(AirControlAreaRepository.class);
        final UserSession session = mock(UserSession.class);
        final RegisterWeatherDataController controller = new RegisterWeatherDataController(authz, weatherRepo, areaRepo);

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
        when(areaRepo.findByAreaCode("PT_NORTH"))
                .thenReturn(Optional.of(new AirControlArea("PT_NORTH", 1, 1, 2, 2, 0)));
        when(weatherRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        final var result = controller.registerWeatherData(
                "PT_NORTH", LocalDateTime.of(2026, 5, 11, 9, 0), 200, 15);

        assertNotNull(result);
        assertEquals("wx@alsafe.com", result.weatherPersonEmail());
        verify(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.WEATHER_PERSON);
    }

    @Test
    void registerFailsWhenAuthorizedButNoSession() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final WeatherDataRepository weatherRepo = mock(WeatherDataRepository.class);
        final AirControlAreaRepository areaRepo = mock(AirControlAreaRepository.class);
        final RegisterWeatherDataController controller = new RegisterWeatherDataController(authz, weatherRepo, areaRepo);

        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.WEATHER_PERSON);
        when(authz.session()).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class, () -> controller.registerWeatherData(
                "PT_NORTH", LocalDateTime.of(2026, 5, 11, 9, 0), 200, 15));
    }

    @Test
    void repositoryPairConstructorChainsAndWorksWithAuthzOverride() throws Exception {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final WeatherDataRepository weatherRepo = mock(WeatherDataRepository.class);
        final AirControlAreaRepository areaRepo = mock(AirControlAreaRepository.class);
        final UserSession session = mock(UserSession.class);
        final RegisterWeatherDataController controller = new RegisterWeatherDataController(weatherRepo, areaRepo);
        setField(controller, "authz", authz);

        final var user = UserBuilderHelper.builder()
                .withUsername("wx")
                .withPassword("Password1")
                .withName("Wx", "Person")
                .withEmail("meteo@aicontrol.local")
                .withRoles(AiControlRoles.WEATHER_PERSON)
                .build();

        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.WEATHER_PERSON);
        when(authz.session()).thenReturn(Optional.of(session));
        when(session.authenticatedUser()).thenReturn(user);
        when(areaRepo.findByAreaCode("PT_NORTH"))
                .thenReturn(Optional.of(new AirControlArea("PT_NORTH", 1, 1, 2, 2, 0)));
        when(weatherRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        assertEquals("meteo@aicontrol.local", controller.registerWeatherData(
                "PT_NORTH", LocalDateTime.of(2026, 5, 11, 10, 0), 45, 3.5).weatherPersonEmail());
    }

    @Test
    void threeArgConstructorRejectsNullAuthz() {
        final WeatherDataRepository weatherRepo = mock(WeatherDataRepository.class);
        final AirControlAreaRepository areaRepo = mock(AirControlAreaRepository.class);
        assertThrows(NullPointerException.class, () ->
                new RegisterWeatherDataController(null, weatherRepo, areaRepo));
    }

    @Test
    void defaultConstructorFailsWithoutPersistenceClasspath() {
        assertThrows(IllegalStateException.class, RegisterWeatherDataController::new);
    }

    private static void setField(final Object target, final String fieldName, final Object value) throws Exception {
        final Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}
