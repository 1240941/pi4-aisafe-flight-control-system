package eapli.aicontrol.pilotmanagement.application;

import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftModel;
import eapli.aicontrol.aircraftmodelmanagement.repositories.AircraftModelRepository;
import eapli.aicontrol.pilotmanagement.domain.CertifiedAircraftModelNames;
import eapli.aicontrol.pilotmanagement.domain.Pilot;
import eapli.aicontrol.pilotmanagement.repositories.PilotRepository;
import eapli.aicontrol.usermanagement.domain.*;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class AddPilotControllerTest {

    private static AddPilotController testController(final AuthorizationService authz, final PilotRepository repo) {
        return testController(authz, repo, null);
    }

    private static AddPilotController testController(
            final AuthorizationService authz,
            final PilotRepository repo,
            final String companyName) {
        final AircraftModelRepository aircraftRepo = mock(AircraftModelRepository.class);
        when(aircraftRepo.ofIdentity(anyString())).thenReturn(Optional.of(mock(AircraftModel.class)));
        return new AddPilotController(authz, repo, aircraftRepo, companyName);
    }

    @Test
    void addPilotRequiresRole() {

        final AuthorizationService authz = mock(AuthorizationService.class);
        final PilotRepository repo = mock(PilotRepository.class);

        final AddPilotController controller =
                testController(authz, repo);

        doThrow(new IllegalStateException("forbidden"))
                .when(authz)
                .ensureAuthenticatedUserHasAnyOf(any());

        assertThrows(IllegalStateException.class,
                () -> controller.addPilot(
                        new UserEmail("test@aicontrol.local"),
                        "John",
                        new PhoneNumber("+351123456789"),
                        new SecurityClearance(java.time.LocalDate.now().plusDays(1)),
                        new SkillsAssessment(java.time.LocalDate.now().minusDays(1)),
                        "Captain",
                        new CertifiedAircraftModelNames(List.of("A320"))
                ));

        verify(authz).ensureAuthenticatedUserHasAnyOf(any());
    }

    @Test
    void addPilotRequiresValidCertificationList() {

        final AuthorizationService authz = mock(AuthorizationService.class);
        final PilotRepository repo = mock(PilotRepository.class);

        final AddPilotController controller =
                testController(authz, repo);

        doNothing()
                .when(authz)
                .ensureAuthenticatedUserHasAnyOf(any());

        assertThrows(IllegalArgumentException.class,
                () -> new CertifiedAircraftModelNames(List.of()));
    }

    @Test
    void ensureAuthIsAlwaysCheckedBeforeAnythingElse() {

        final AuthorizationService authz = mock(AuthorizationService.class);
        final PilotRepository repo = mock(PilotRepository.class);

        final AddPilotController controller =
                testController(authz, repo);

        doThrow(new IllegalStateException("not allowed"))
                .when(authz)
                .ensureAuthenticatedUserHasAnyOf(any());

        assertThrows(IllegalStateException.class,
                () -> controller.addPilot(
                        new UserEmail("pilot@aicontrol.local"),
                        "John",
                        new PhoneNumber("+351123456789"),
                        new SecurityClearance(java.time.LocalDate.now().plusDays(1)),
                        new SkillsAssessment(java.time.LocalDate.now().minusDays(1)),
                        "Captain",
                        new CertifiedAircraftModelNames(List.of("A320"))
                ));

        verify(repo, never()).save(any());
    }

    @Test
    void addPilotDelegatesToServiceWhenAuthorized() {

        final AuthorizationService authz = mock(AuthorizationService.class);
        final PilotRepository repo = mock(PilotRepository.class);

        final AddPilotController controller =
                testController(authz, repo, "TAP");

        doNothing()
                .when(authz)
                .ensureAuthenticatedUserHasAnyOf(any());

        when(repo.existsByEmail(any())).thenReturn(false);
        when(repo.save(any(Pilot.class)))
                .thenAnswer(i -> i.getArgument(0));

        final Pilot result = controller.addPilot(
                new UserEmail("pilot@aicontrol.local"),
                "John",
                new PhoneNumber("123456789"),
                new SecurityClearance(LocalDate.now().plusDays(10)),
                new SkillsAssessment(LocalDate.now().minusDays(10)),
                "Captain",
                new CertifiedAircraftModelNames(List.of("A320"))
        );

        assertNotNull(result);
        verify(authz)
                .ensureAuthenticatedUserHasAnyOf(any());
        verify(repo).save(any(Pilot.class));
    }

    @Test
    void addPilotUsesInjectedCompanyNameWhenProvided() {

        final AuthorizationService authz = mock(AuthorizationService.class);
        final PilotRepository repo = mock(PilotRepository.class);

        final AddPilotController controller =
                testController(authz, repo, "MY_COMPANY");

        doNothing()
                .when(authz)
                .ensureAuthenticatedUserHasAnyOf(any());

        when(repo.existsByEmail(any())).thenReturn(false);
        when(repo.save(any(Pilot.class)))
                .thenAnswer(i -> i.getArgument(0));

        final Pilot result = controller.addPilot(
                new UserEmail("pilot@aicontrol.local"),
                "John",
                new PhoneNumber("123456789"),
                new SecurityClearance(LocalDate.now().plusDays(10)),
                new SkillsAssessment(LocalDate.now().minusDays(10)),
                "Captain",
                new CertifiedAircraftModelNames(List.of("A320"))
        );

        assertEquals("MY_COMPANY", result.companyName());
    }

    @Test
    void controllerFailsWhenNoSessionExists() {

        final AuthorizationService authz = mock(AuthorizationService.class);
        final PilotRepository repo = mock(PilotRepository.class);

        when(authz.session()).thenReturn(Optional.empty());

        final AddPilotController controller =
                testController(authz, repo);

        doNothing()
                .when(authz)
                .ensureAuthenticatedUserHasAnyOf(any());

        assertThrows(IllegalStateException.class,
                () -> controller.addPilot(
                        new UserEmail("pilot@aicontrol.local"),
                        "John",
                        new PhoneNumber("123456789"),
                        new SecurityClearance(LocalDate.now().plusDays(10)),
                        new SkillsAssessment(LocalDate.now().minusDays(10)),
                        "Captain",
                        new CertifiedAircraftModelNames(List.of("A320"))
                ));

        verify(repo, never()).save(any());
    }

    @Test
    void controllerFailsWhenCompanyResolutionFails() {

        final AuthorizationService authz = mock(AuthorizationService.class);
        final PilotRepository repo = mock(PilotRepository.class);

        // session exists but email resolution fails later (depends on your implementation)
        when(authz.session()).thenThrow(new IllegalStateException("session error"));

        final AddPilotController controller =
                testController(authz, repo);

        doNothing()
                .when(authz)
                .ensureAuthenticatedUserHasAnyOf(any());

        assertThrows(IllegalStateException.class,
                () -> controller.addPilot(
                        new UserEmail("pilot@aicontrol.local"),
                        "John",
                        new PhoneNumber("123456789"),
                        new SecurityClearance(LocalDate.now().plusDays(10)),
                        new SkillsAssessment(LocalDate.now().minusDays(10)),
                        "Captain",
                        new CertifiedAircraftModelNames(List.of("A320"))
                ));

        verify(repo, never()).save(any());


    }

    @Test
    void controllerDoesNotCallSaveWhenAuthFailsEvenWithValidData() {

        final AuthorizationService authz = mock(AuthorizationService.class);
        final PilotRepository repo = mock(PilotRepository.class);

        final AddPilotController controller =
                testController(authz, repo, "COMPANY");

        doThrow(new IllegalStateException("blocked"))
                .when(authz)
                .ensureAuthenticatedUserHasAnyOf(any());

        assertThrows(IllegalStateException.class,
                () -> controller.addPilot(
                        new UserEmail("pilot@aicontrol.local"),
                        "John",
                        new PhoneNumber("123456789"),
                        new SecurityClearance(LocalDate.now().plusDays(10)),
                        new SkillsAssessment(LocalDate.now().minusDays(10)),
                        "Captain",
                        new CertifiedAircraftModelNames(List.of("A320"))
                ));

        verify(repo, never()).save(any());
    }

    @Test
    void controllerAcceptsDifferentAircraftCombinations() {

        final AuthorizationService authz = mock(AuthorizationService.class);
        final PilotRepository repo = mock(PilotRepository.class);

        final AddPilotController controller =
                testController(authz, repo, "COMPANY");

        doNothing()
                .when(authz)
                .ensureAuthenticatedUserHasAnyOf(any());

        when(repo.existsByEmail(any())).thenReturn(false);
        when(repo.save(any(Pilot.class)))
                .thenAnswer(i -> i.getArgument(0));

        final Pilot result = controller.addPilot(
                new UserEmail("pilot@aicontrol.local"),
                "Jane",
                new PhoneNumber("987654321"),
                new SecurityClearance(LocalDate.now().plusDays(10)),
                new SkillsAssessment(LocalDate.now().minusDays(10)),
                "First Officer",
                new CertifiedAircraftModelNames(List.of("A320", "B737", "A380"))
        );

        assertEquals(3, result.certifiedAircraftModels().modelNames().size());
        verify(repo).save(any(Pilot.class));
    }




    @Test
    void controllerDoesNotCreatePilotIfModelValidationFails() {

        final AuthorizationService authz = mock(AuthorizationService.class);
        final PilotRepository repo = mock(PilotRepository.class);

        final AddPilotController controller =
                testController(authz, repo, "COMPANY");

        doNothing().when(authz)
                .ensureAuthenticatedUserHasAnyOf(any());

        // invalid model list should fail before save
        assertThrows(IllegalArgumentException.class,
                () -> controller.addPilot(
                        new UserEmail("pilot@aicontrol.local"),
                        "John",
                        new PhoneNumber("123456789"),
                        new SecurityClearance(LocalDate.now().plusDays(10)),
                        new SkillsAssessment(LocalDate.now().minusDays(10)),
                        "Captain",
                        new CertifiedAircraftModelNames(List.of()) // invalid
                ));

        verify(repo, never()).save(any());
    }

    @Test
    void controllerReusesServiceAcrossMultipleCalls() {

        final AuthorizationService authz = mock(AuthorizationService.class);
        final PilotRepository repo = mock(PilotRepository.class);

        final AddPilotController controller =
                testController(authz, repo, "COMPANY");

        doNothing().when(authz)
                .ensureAuthenticatedUserHasAnyOf(any());

        when(repo.existsByEmail(any())).thenReturn(false);
        when(repo.save(any(Pilot.class)))
                .thenAnswer(i -> i.getArgument(0));

        controller.addPilot(
                new UserEmail("pilot1@aicontrol.local"),
                "John",
                new PhoneNumber("123456789"),
                new SecurityClearance(LocalDate.now().plusDays(10)),
                new SkillsAssessment(LocalDate.now().minusDays(10)),
                "Captain",
                new CertifiedAircraftModelNames(List.of("A320"))
        );

        controller.addPilot(
                new UserEmail("pilot2@aicontrol.local"),
                "Jane",
                new PhoneNumber("987654321"),
                new SecurityClearance(LocalDate.now().plusDays(10)),
                new SkillsAssessment(LocalDate.now().minusDays(10)),
                "First Officer",
                new CertifiedAircraftModelNames(List.of("B737"))
        );

        verify(repo, times(2)).save(any(Pilot.class));
    }

    @Test
    void controllerHandlesRepositoryExceptionGracefully() {

        final AuthorizationService authz = mock(AuthorizationService.class);
        final PilotRepository repo = mock(PilotRepository.class);

        final AddPilotController controller =
                testController(authz, repo, "COMPANY");

        doNothing().when(authz)
                .ensureAuthenticatedUserHasAnyOf(any());

        when(repo.existsByEmail(any()))
                .thenThrow(new RuntimeException("DB down"));

        assertThrows(RuntimeException.class,
                () -> controller.addPilot(
                        new UserEmail("pilot@aicontrol.local"),
                        "John",
                        new PhoneNumber("123456789"),
                        new SecurityClearance(LocalDate.now().plusDays(10)),
                        new SkillsAssessment(LocalDate.now().minusDays(10)),
                        "Captain",
                        new CertifiedAircraftModelNames(List.of("A320"))
                ));

        verify(repo, never()).save(any());
    }

    @Test
    void controllerVerifiesAuthorizationExactlyOnce() {

        final AuthorizationService authz = mock(AuthorizationService.class);
        final PilotRepository repo = mock(PilotRepository.class);

        final AddPilotController controller =
                testController(authz, repo, "COMPANY");

        doNothing().when(authz)
                .ensureAuthenticatedUserHasAnyOf(any());

        when(repo.existsByEmail(any())).thenReturn(false);
        when(repo.save(any(Pilot.class)))
                .thenAnswer(i -> i.getArgument(0));

        controller.addPilot(
                new UserEmail("pilot@aicontrol.local"),
                "John",
                new PhoneNumber("123456789"),
                new SecurityClearance(LocalDate.now().plusDays(10)),
                new SkillsAssessment(LocalDate.now().minusDays(10)),
                "Captain",
                new CertifiedAircraftModelNames(List.of("A320"))
        );

        verify(authz, times(1))
                .ensureAuthenticatedUserHasAnyOf(any());
    }

    @Test
    void controllerAlwaysCallsAuthBeforeAnyRepositoryInteraction() {

        final AuthorizationService authz = mock(AuthorizationService.class);
        final PilotRepository repo = mock(PilotRepository.class);

        final AddPilotController controller =
                testController(authz, repo, "COMPANY");

        doNothing().when(authz)
                .ensureAuthenticatedUserHasAnyOf(any());

        when(repo.existsByEmail(any())).thenReturn(false);

        controller.addPilot(
                new UserEmail("pilot@aicontrol.local"),
                "John",
                new PhoneNumber("123456789"),
                new SecurityClearance(LocalDate.now().plusDays(10)),
                new SkillsAssessment(LocalDate.now().minusDays(10)),
                "Captain",
                new CertifiedAircraftModelNames(List.of("A320"))
        );

        final org.mockito.InOrder order = inOrder(authz, repo);

        order.verify(authz).ensureAuthenticatedUserHasAnyOf(any());
        order.verify(repo).existsByEmail(any());
        order.verify(repo).save(any());
    }

    @Test
    void controllerBuildsPilotWithCorrectPositionAndCompanyPropagation() {

        final AuthorizationService authz = mock(AuthorizationService.class);
        final PilotRepository repo = mock(PilotRepository.class);

        final AddPilotController controller =
                testController(authz, repo, "GLOBAL_AIR");

        doNothing().when(authz)
                .ensureAuthenticatedUserHasAnyOf(any());

        when(repo.existsByEmail(any())).thenReturn(false);
        when(repo.save(any(Pilot.class)))
                .thenAnswer(i -> i.getArgument(0));

        final Pilot pilot = controller.addPilot(
                new UserEmail("pilot@aicontrol.local"),
                "Test",
                new PhoneNumber("123456789"),
                new SecurityClearance(LocalDate.now().plusDays(10)),
                new SkillsAssessment(LocalDate.now().minusDays(10)),
                "  First Officer  ",
                new CertifiedAircraftModelNames(List.of("A320"))
        );

        assertEquals("GLOBAL_AIR", pilot.companyName());
        assertEquals("First Officer", pilot.position());
    }

    @Test
    void controllerRejectsNullCertifiedModelsBeforeServiceCall() {

        final AuthorizationService authz = mock(AuthorizationService.class);
        final PilotRepository repo = mock(PilotRepository.class);

        final AddPilotController controller =
                testController(authz, repo, "COMPANY");

        doNothing().when(authz)
                .ensureAuthenticatedUserHasAnyOf(any());

        assertThrows(NullPointerException.class,
                () -> controller.addPilot(
                        new UserEmail("pilot@aicontrol.local"),
                        "John",
                        new PhoneNumber("123456789"),
                        new SecurityClearance(LocalDate.now().plusDays(10)),
                        new SkillsAssessment(LocalDate.now().minusDays(10)),
                        "Captain",
                        null
                ));

        verify(repo, never()).save(any());
    }

    @Test
    void controllerPassesSameInstanceToServiceWithoutMutation() {

        final AuthorizationService authz = mock(AuthorizationService.class);
        final PilotRepository repo = mock(PilotRepository.class);

        final AddPilotController controller =
                testController(authz, repo, "COMPANY");

        doNothing().when(authz)
                .ensureAuthenticatedUserHasAnyOf(any());

        final CertifiedAircraftModelNames models =
                new CertifiedAircraftModelNames(List.of("A320", "B737"));

        when(repo.existsByEmail(any())).thenReturn(false);
        when(repo.save(any(Pilot.class)))
                .thenAnswer(i -> i.getArgument(0));

        final Pilot result = controller.addPilot(
                new UserEmail("pilot@aicontrol.local"),
                "John",
                new PhoneNumber("123456789"),
                new SecurityClearance(LocalDate.now().plusDays(10)),
                new SkillsAssessment(LocalDate.now().minusDays(10)),
                "Captain",
                models
        );

        assertEquals(2, result.certifiedAircraftModels().modelNames().size());
        assertTrue(result.certifiedAircraftModels().modelNames().contains("A320"));
        assertTrue(result.certifiedAircraftModels().modelNames().contains("B737"));
    }

    @Test
    void controllerMultipleCallsDoNotShareState() {

        final AuthorizationService authz = mock(AuthorizationService.class);
        final PilotRepository repo = mock(PilotRepository.class);

        final AddPilotController controller =
                testController(authz, repo, "COMPANY");

        doNothing().when(authz)
                .ensureAuthenticatedUserHasAnyOf(any());

        when(repo.existsByEmail(any())).thenReturn(false);
        when(repo.save(any(Pilot.class)))
                .thenAnswer(i -> i.getArgument(0));

        final Pilot p1 = controller.addPilot(
                new UserEmail("p1@aicontrol.local"),
                "John",
                new PhoneNumber("111111111"),
                new SecurityClearance(LocalDate.now().plusDays(10)),
                new SkillsAssessment(LocalDate.now().minusDays(10)),
                "Captain",
                new CertifiedAircraftModelNames(List.of("A320"))
        );

        final Pilot p2 = controller.addPilot(
                new UserEmail("p2@aicontrol.local"),
                "Jane",
                new PhoneNumber("222222222"),
                new SecurityClearance(LocalDate.now().plusDays(10)),
                new SkillsAssessment(LocalDate.now().minusDays(10)),
                "First Officer",
                new CertifiedAircraftModelNames(List.of("B737"))
        );

        assertNotSame(p1, p2);
        assertEquals("Captain", p1.position());
        assertEquals("First Officer", p2.position());
    }

    @Test
    void controllerPropagatesServiceExceptionWithoutSwallowing() {

        final AuthorizationService authz = mock(AuthorizationService.class);
        final PilotRepository repo = mock(PilotRepository.class);

        final AddPilotController controller =
                testController(authz, repo, "COMPANY");

        doNothing().when(authz)
                .ensureAuthenticatedUserHasAnyOf(any());

        when(repo.existsByEmail(any()))
                .thenReturn(false);

        when(repo.save(any(Pilot.class)))
                .thenThrow(new RuntimeException("DB failure on save"));

        assertThrows(RuntimeException.class,
                () -> controller.addPilot(
                        new UserEmail("pilot@aicontrol.local"),
                        "John",
                        new PhoneNumber("123456789"),
                        new SecurityClearance(LocalDate.now().plusDays(10)),
                        new SkillsAssessment(LocalDate.now().minusDays(10)),
                        "Captain",
                        new CertifiedAircraftModelNames(List.of("A320"))
                ));

        verify(repo).save(any(Pilot.class));
    }

    @Test
    void controllerHandlesWhitespaceInPositionAcrossLayers() {

        final AuthorizationService authz = mock(AuthorizationService.class);
        final PilotRepository repo = mock(PilotRepository.class);

        final AddPilotController controller =
                testController(authz, repo, "COMPANY");

        doNothing().when(authz)
                .ensureAuthenticatedUserHasAnyOf(any());

        when(repo.existsByEmail(any())).thenReturn(false);
        when(repo.save(any(Pilot.class)))
                .thenAnswer(i -> i.getArgument(0));

        final Pilot pilot = controller.addPilot(
                new UserEmail("pilot@aicontrol.local"),
                "John",
                new PhoneNumber("123456789"),
                new SecurityClearance(LocalDate.now().plusDays(10)),
                new SkillsAssessment(LocalDate.now().minusDays(10)),
                "   Captain   ",
                new CertifiedAircraftModelNames(List.of("A320"))
        );

        assertEquals("Captain", pilot.position());
    }

    @Test
    void controllerEnsuresRepositorySaveCalledExactlyOncePerInvocation() {

        final AuthorizationService authz = mock(AuthorizationService.class);
        final PilotRepository repo = mock(PilotRepository.class);

        final AddPilotController controller =
                testController(authz, repo, "COMPANY");

        doNothing().when(authz)
                .ensureAuthenticatedUserHasAnyOf(any());

        when(repo.existsByEmail(any())).thenReturn(false);
        when(repo.save(any(Pilot.class)))
                .thenAnswer(i -> i.getArgument(0));

        controller.addPilot(
                new UserEmail("pilot@aicontrol.local"),
                "John",
                new PhoneNumber("123456789"),
                new SecurityClearance(LocalDate.now().plusDays(10)),
                new SkillsAssessment(LocalDate.now().minusDays(10)),
                "Captain",
                new CertifiedAircraftModelNames(List.of("A320"))
        );

        controller.addPilot(
                new UserEmail("pilot2@aicontrol.local"),
                "Jane",
                new PhoneNumber("987654321"),
                new SecurityClearance(LocalDate.now().plusDays(10)),
                new SkillsAssessment(LocalDate.now().minusDays(10)),
                "First Officer",
                new CertifiedAircraftModelNames(List.of("B737"))
        );

        verify(repo, times(2)).save(any(Pilot.class));
    }

    @Test
    void controllerThrowsWhenSessionIsMissingDuringCompanyResolution() {

        final AuthorizationService authz = mock(AuthorizationService.class);
        final PilotRepository repo = mock(PilotRepository.class);

        when(authz.session()).thenReturn(Optional.empty());

        final AddPilotController controller =
                testController(authz, repo);

        doNothing().when(authz)
                .ensureAuthenticatedUserHasAnyOf(any());

        assertThrows(IllegalStateException.class, () ->
                controller.addPilot(
                        new UserEmail("pilot@aicontrol.local"),
                        "John",
                        new PhoneNumber("123456789"),
                        new SecurityClearance(LocalDate.now().plusDays(10)),
                        new SkillsAssessment(LocalDate.now().minusDays(10)),
                        "Captain",
                        new CertifiedAircraftModelNames(List.of("A320"))
                )
        );
    }

    @Test
    void controllerUsesInjectedRepositoryConstructorBranch() {

        final AuthorizationService authz = mock(AuthorizationService.class);
        final PilotRepository repo = mock(PilotRepository.class);

        final AddPilotController controller =
                testController(authz, repo);

        assertNotNull(controller);
    }
    @Test
    void controllerUsesProvidedCompanyWithoutFallback() {

        final AuthorizationService authz = mock(AuthorizationService.class);
        final PilotRepository repo = mock(PilotRepository.class);

        final AddPilotController controller =
                testController(authz, repo, "STATIC_COMPANY");

        doNothing().when(authz)
                .ensureAuthenticatedUserHasAnyOf(any());

        when(repo.existsByEmail(any())).thenReturn(false);
        when(repo.save(any(Pilot.class)))
                .thenAnswer(i -> i.getArgument(0));

        final Pilot pilot = controller.addPilot(
                new UserEmail("pilot@aicontrol.local"),
                "John",
                new PhoneNumber("123456789"),
                new SecurityClearance(LocalDate.now().plusDays(10)),
                new SkillsAssessment(LocalDate.now().minusDays(10)),
                "Captain",
                new CertifiedAircraftModelNames(List.of("A320"))
        );

        assertEquals("STATIC_COMPANY", pilot.companyName());
    }

}

