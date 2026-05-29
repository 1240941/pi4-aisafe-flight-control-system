package eapli.aicontrol.weatherdatamanagement.application;

import eapli.aicontrol.aircontrolareamanagement.domain.AirControlArea;
import eapli.aicontrol.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aicontrol.usermanagement.domain.AiControlPasswordPolicy;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.aicontrol.weatherdatamanagement.domain.WeatherData;
import eapli.aicontrol.weatherdatamanagement.repositories.WeatherDataRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.domain.model.PlainTextEncoder;
import eapli.framework.infrastructure.authz.domain.model.Username;
import eapli.framework.infrastructure.authz.domain.repositories.UserRepository;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ConsultWeatherDataControllerTest {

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
  void consultRequiresAuthorizedRole() {
    final AuthorizationService authz = mock(AuthorizationService.class);
    final WeatherDataRepository weatherRepo = mock(WeatherDataRepository.class);
    final AirControlAreaRepository areaRepo = mock(AirControlAreaRepository.class);
    final ConsultWeatherDataController controller = new ConsultWeatherDataController(authz, weatherRepo, areaRepo);

    doThrow(new IllegalStateException("forbidden"))
        .when(authz).ensureAuthenticatedUserHasAnyOf(
            AiControlRoles.WEATHER_PERSON,
            AiControlRoles.PILOT,
            AiControlRoles.FLIGHT_CONTROL_OPERATOR);

    assertThrows(IllegalStateException.class, () ->
        controller.consultWeatherData("PT_NORTH", LocalDate.of(2026, 5, 11)));
  }

  @Test
  void consultDelegatesWhenAuthorizedAsPilot() {
    final AuthorizationService authz = mock(AuthorizationService.class);
    final WeatherDataRepository weatherRepo = mock(WeatherDataRepository.class);
    final AirControlAreaRepository areaRepo = mock(AirControlAreaRepository.class);
    final ConsultWeatherDataController controller = new ConsultWeatherDataController(authz, weatherRepo, areaRepo);
    final LocalDate day = LocalDate.of(2026, 5, 11);
    final WeatherData row = new WeatherData(
        LocalDateTime.of(2026, 5, 11, 10, 0), 90, 5, "PT_NORTH", "wx@alsafe.com");

    doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(
        AiControlRoles.WEATHER_PERSON,
        AiControlRoles.PILOT,
        AiControlRoles.FLIGHT_CONTROL_OPERATOR);
    when(areaRepo.findByAreaCode("PT_NORTH"))
        .thenReturn(Optional.of(new AirControlArea("PT_NORTH", 1, 1, 2, 2, 0)));
    when(weatherRepo.findByAreaCodeAndDay("PT_NORTH", day)).thenReturn(List.of(row));

    final Iterable<WeatherData> result = controller.consultWeatherData("PT_NORTH", day);

    assertEquals(List.of(row), result);
    verify(authz).ensureAuthenticatedUserHasAnyOf(
        AiControlRoles.WEATHER_PERSON,
        AiControlRoles.PILOT,
        AiControlRoles.FLIGHT_CONTROL_OPERATOR);
  }

  @Test
  void consultPropagatesUnknownAreaFromService() {
    final AuthorizationService authz = mock(AuthorizationService.class);
    final WeatherDataRepository weatherRepo = mock(WeatherDataRepository.class);
    final AirControlAreaRepository areaRepo = mock(AirControlAreaRepository.class);
    final ConsultWeatherDataController controller = new ConsultWeatherDataController(authz, weatherRepo, areaRepo);

    doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(
        AiControlRoles.WEATHER_PERSON,
        AiControlRoles.PILOT,
        AiControlRoles.FLIGHT_CONTROL_OPERATOR);
    when(areaRepo.findByAreaCode("UNKNOWN")).thenReturn(Optional.empty());

    assertThrows(IllegalArgumentException.class, () ->
        controller.consultWeatherData("UNKNOWN", LocalDate.of(2026, 5, 11)));
  }

  @Test
  void repositoryPairConstructorChainsAndWorksWithAuthzOverride() throws Exception {
    final AuthorizationService authz = mock(AuthorizationService.class);
    final WeatherDataRepository weatherRepo = mock(WeatherDataRepository.class);
    final AirControlAreaRepository areaRepo = mock(AirControlAreaRepository.class);
    final ConsultWeatherDataController controller = new ConsultWeatherDataController(weatherRepo, areaRepo);
    setField(controller, "authz", authz);
    final LocalDate day = LocalDate.of(2026, 5, 11);

    doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(
        AiControlRoles.WEATHER_PERSON,
        AiControlRoles.PILOT,
        AiControlRoles.FLIGHT_CONTROL_OPERATOR);
    when(areaRepo.findByAreaCode("PT_NORTH"))
        .thenReturn(Optional.of(new AirControlArea("PT_NORTH", 1, 1, 2, 2, 0)));
    when(weatherRepo.findByAreaCodeAndDay("PT_NORTH", day)).thenReturn(List.of());

    controller.consultWeatherData("PT_NORTH", day);

    verify(authz).ensureAuthenticatedUserHasAnyOf(
        AiControlRoles.WEATHER_PERSON,
        AiControlRoles.PILOT,
        AiControlRoles.FLIGHT_CONTROL_OPERATOR);
  }

  @Test
  void threeArgConstructorRejectsNullAuthz() {
    final WeatherDataRepository weatherRepo = mock(WeatherDataRepository.class);
    final AirControlAreaRepository areaRepo = mock(AirControlAreaRepository.class);
    assertThrows(NullPointerException.class, () ->
        new ConsultWeatherDataController(null, weatherRepo, areaRepo));
  }

  @Test
  void defaultConstructorFailsWithoutPersistenceClasspath() {
    assertThrows(IllegalStateException.class, ConsultWeatherDataController::new);
  }

  private static void setField(final Object target, final String fieldName, final Object value) throws Exception {
    final Field field = target.getClass().getDeclaredField(fieldName);
    field.setAccessible(true);
    field.set(target, value);
  }
}
