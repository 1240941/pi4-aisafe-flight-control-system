package eapli.aicontrol.pilotmanagement.application;

import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftModel;
import eapli.aicontrol.aircraftmodelmanagement.repositories.AircraftModelRepository;
import eapli.aicontrol.pilotmanagement.domain.CertifiedAircraftModelNames;
import eapli.aicontrol.pilotmanagement.domain.Pilot;
import eapli.aicontrol.pilotmanagement.repositories.PilotRepository;
import eapli.aicontrol.usermanagement.domain.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class AddPilotServiceTest {

    private PilotRepository repository;
    private AircraftModelRepository aircraftModels;
    private AddPilotService service;

    @BeforeEach
    void setUp() {
        repository = mock(PilotRepository.class);
        aircraftModels = mock(AircraftModelRepository.class);
        when(aircraftModels.ofIdentity(anyString())).thenReturn(Optional.of(mock(AircraftModel.class)));
        service = new AddPilotService(repository, aircraftModels);
    }

    private UserEmail validEmail() {
        return new UserEmail("pilot@aicontrol.local");
    }

    private PhoneNumber validPhone() {
        return new PhoneNumber("+351123456789");
    }

    private SecurityClearance validSecurity() {
        return new SecurityClearance(LocalDate.now().plusDays(10));
    }

    private SkillsAssessment validSkills() {
        return new SkillsAssessment(LocalDate.now().minusYears(1));
    }

    private CertifiedAircraftModelNames validModels() {
        return new CertifiedAircraftModelNames(List.of("A320"));
    }

    @Test
    void addPilotSuccessfully() {

        UserEmail email = validEmail();

        when(repository.existsByEmail(email)).thenReturn(false);
        when(repository.save(any(Pilot.class))).thenAnswer(i -> i.getArgument(0));

        Pilot result = service.addPilot(
                email,
                "John Doe",
                validPhone(),
                validSecurity(),
                validSkills(),
                "AIRLINE_X",
                "Captain",
                validModels()
        );

        assertNotNull(result);
        verify(repository).existsByEmail(email);
        verify(repository).save(any(Pilot.class));
    }

    @Test
    void rejectWhenAircraftModelNotRegistered() {
        when(repository.existsByEmail(any())).thenReturn(false);
        when(aircraftModels.ofIdentity("UNKNOWN")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                service.addPilot(
                        validEmail(),
                        "John Doe",
                        validPhone(),
                        validSecurity(),
                        validSkills(),
                        "AIRLINE_X",
                        "Captain",
                        new CertifiedAircraftModelNames(List.of("UNKNOWN"))
                ));
        verify(repository, never()).save(any());
    }

    @Test
    void rejectWhenPilotAlreadyExists() {

        UserEmail email = validEmail();

        when(repository.existsByEmail(email)).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () ->
                service.addPilot(
                        email,
                        "John Doe",
                        validPhone(),
                        validSecurity(),
                        validSkills(),
                        "AIRLINE_X",
                        "Captain",
                        validModels()
                )
        );

        verify(repository).existsByEmail(email);
        verify(repository, never()).save(any());
    }

    @Test
    void repositorySaveIsCalledWithCorrectPilotData() {

        UserEmail email = validEmail();

        when(repository.existsByEmail(email)).thenReturn(false);
        when(repository.save(any(Pilot.class))).thenAnswer(i -> i.getArgument(0));

        service.addPilot(
                email,
                "Jane Smith",
                validPhone(),
                validSecurity(),
                validSkills(),
                "AIRLINE_Y",
                "First Officer",
                new CertifiedAircraftModelNames(List.of("B737"))
        );

        verify(repository).save(argThat(pilot ->
                pilot.companyName().equals("AIRLINE_Y") &&
                        pilot.position().equals("First Officer") &&
                        pilot.certifiedAircraftModels().modelNames().contains("B737")
        ));
    }

    @Test
    void trimsCompanyNameAndPosition() {

        UserEmail email = validEmail();

        when(repository.existsByEmail(email)).thenReturn(false);
        when(repository.save(any(Pilot.class))).thenAnswer(i -> i.getArgument(0));

        Pilot result = service.addPilot(
                email,
                "Test User",
                validPhone(),
                validSecurity(),
                validSkills(),
                "  AIRLINE_X  ",
                "  Captain  ",
                validModels()
        );

        assertEquals("AIRLINE_X", result.companyName());
        assertEquals("Captain", result.position());
    }

    @Test
    void multipleModelsAreStoredCorrectly() {

        UserEmail email = validEmail();

        when(repository.existsByEmail(email)).thenReturn(false);
        when(repository.save(any(Pilot.class))).thenAnswer(i -> i.getArgument(0));

        Pilot result = service.addPilot(
                email,
                "Multi Model Pilot",
                validPhone(),
                validSecurity(),
                validSkills(),
                "AIRLINE_X",
                "Captain",
                new CertifiedAircraftModelNames(List.of("A320", "B737", "A380"))
        );

        assertEquals(3, result.certifiedAircraftModels().modelNames().size());
        assertTrue(result.certifiedAircraftModels().modelNames().contains("A380"));
    }

    @Test
    void repositoryIsNotCalledWhenDuplicateEmailDetected() {

        UserEmail email = validEmail();

        when(repository.existsByEmail(email)).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () ->
                service.addPilot(
                        email,
                        "Blocked User",
                        validPhone(),
                        validSecurity(),
                        validSkills(),
                        "AIRLINE_X",
                        "Captain",
                        validModels()
                )
        );

        verify(repository, never()).save(any());
    }

    @Test
    void repositoryMethodsAreCalledInCorrectOrder() {

        UserEmail email = validEmail();

        when(repository.existsByEmail(email)).thenReturn(false);
        when(repository.save(any(Pilot.class))).thenAnswer(i -> i.getArgument(0));

        service.addPilot(
                email,
                "John Doe",
                validPhone(),
                validSecurity(),
                validSkills(),
                "AIRLINE_X",
                "Captain",
                validModels()
        );

        InOrder inOrder = inOrder(repository);

        inOrder.verify(repository).existsByEmail(email);
        inOrder.verify(repository).save(any(Pilot.class));
    }

    @Test
    void propagateExceptionFromRepositoryExistsCheck() {

        UserEmail email = validEmail();

        when(repository.existsByEmail(email))
                .thenThrow(new IllegalStateException("DB failure"));

        assertThrows(IllegalStateException.class, () ->
                service.addPilot(
                        email,
                        "John",
                        validPhone(),
                        validSecurity(),
                        validSkills(),
                        "AIRLINE_X",
                        "Captain",
                        validModels()
                )
        );

        verify(repository, never()).save(any());
    }

    @Test
    void repeatedCallsWithSameEmailBehaveConsistently() {

        UserEmail email = validEmail();

        when(repository.existsByEmail(email)).thenReturn(false);
        when(repository.save(any(Pilot.class))).thenAnswer(i -> i.getArgument(0));

        Pilot p1 = service.addPilot(
                email,
                "John",
                validPhone(),
                validSecurity(),
                validSkills(),
                "AIRLINE_X",
                "Captain",
                validModels()
        );

        Pilot p2 = service.addPilot(
                email,
                "John",
                validPhone(),
                validSecurity(),
                validSkills(),
                "AIRLINE_X",
                "Captain",
                validModels()
        );

        assertNotSame(p1, p2);
        verify(repository, times(2)).save(any(Pilot.class));
    }

    @Test
    void serviceRejectsNullCertifiedModels() {

        UserEmail email = validEmail();

        when(repository.existsByEmail(email)).thenReturn(false);

        assertThrows(NullPointerException.class,
                () -> service.addPilot(
                        email,
                        "John",
                        validPhone(),
                        validSecurity(),
                        validSkills(),
                        "AIRLINE_X",
                        "Captain",
                        null
                ));

        verify(repository, never()).save(any());
    }

    @Test
    void serviceRejectsBlankCompanyName() {

        UserEmail email = validEmail();

        when(repository.existsByEmail(email)).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> service.addPilot(
                        email,
                        "John",
                        validPhone(),
                        validSecurity(),
                        validSkills(),
                        "   ",
                        "Captain",
                        validModels()
                ));

        verify(repository, never()).save(any());
    }

    @Test
    void serviceRejectsBlankPosition() {

        UserEmail email = validEmail();

        when(repository.existsByEmail(email)).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> service.addPilot(
                        email,
                        "John",
                        validPhone(),
                        validSecurity(),
                        validSkills(),
                        "AIRLINE_X",
                        "   ",
                        validModels()
                ));

        verify(repository, never()).save(any());
    }


    @Test
    void serviceRejectsNullEmail() {

        when(repository.existsByEmail(null)).thenThrow(new NullPointerException());

        assertThrows(NullPointerException.class,
                () -> service.addPilot(
                        null,
                        "John",
                        validPhone(),
                        validSecurity(),
                        validSkills(),
                        "AIRLINE_X",
                        "Captain",
                        validModels()
                ));
    }

    @Test
    void serviceRejectsNullPhone() {

        UserEmail email = validEmail();

        when(repository.existsByEmail(email)).thenReturn(false);

        assertThrows(RuntimeException.class,
                () -> service.addPilot(
                        email,
                        "John",
                        null,
                        validSecurity(),
                        validSkills(),
                        "AIRLINE_X",
                        "Captain",
                        validModels()
                ));
    }

    @Test
    void serviceRejectsNullSecurity() {

        UserEmail email = validEmail();

        when(repository.existsByEmail(email)).thenReturn(false);

        assertThrows(RuntimeException.class,
                () -> service.addPilot(
                        email,
                        "John",
                        validPhone(),
                        null,
                        validSkills(),
                        "AIRLINE_X",
                        "Captain",
                        validModels()
                ));
    }

    @Test
    void serviceRejectsNullSkills() {

        UserEmail email = validEmail();

        when(repository.existsByEmail(email)).thenReturn(false);

        assertThrows(RuntimeException.class,
                () -> service.addPilot(
                        email,
                        "John",
                        validPhone(),
                        validSecurity(),
                        null,
                        "AIRLINE_X",
                        "Captain",
                        validModels()
                ));
    }

    @Test
    void serviceRejectsBlankName() {

        UserEmail email = validEmail();

        when(repository.existsByEmail(email)).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> service.addPilot(
                        email,
                        "   ",
                        validPhone(),
                        validSecurity(),
                        validSkills(),
                        "AIRLINE_X",
                        "Captain",
                        validModels()
                ));

        verify(repository, never()).save(any());
    }

    @Test
    void serviceAcceptsManyConsecutiveValidInsertions() {

        UserEmail email1 = new UserEmail("p1@aicontrol.local");
        UserEmail email2 = new UserEmail("p2@aicontrol.local");

        when(repository.existsByEmail(any())).thenReturn(false);
        when(repository.save(any(Pilot.class))).thenAnswer(i -> i.getArgument(0));

        service.addPilot(email1, "A", validPhone(), validSecurity(), validSkills(), "C1", "Captain", validModels());
        service.addPilot(email2, "B", validPhone(), validSecurity(), validSkills(), "C1", "Captain", validModels());

        verify(repository, times(2)).save(any());
    }

    @Test
    void serviceHandlesDifferentCompaniesIndependently() {

        UserEmail email1 = new UserEmail("a@aicontrol.local");
        UserEmail email2 = new UserEmail("b@aicontrol.local");

        when(repository.existsByEmail(any())).thenReturn(false);
        when(repository.save(any(Pilot.class))).thenAnswer(i -> i.getArgument(0));

        Pilot p1 = service.addPilot(email1, "A", validPhone(), validSecurity(), validSkills(), "COMP1", "Captain", validModels());
        Pilot p2 = service.addPilot(email2, "B", validPhone(), validSecurity(), validSkills(), "COMP2", "Captain", validModels());

        assertNotEquals(p1.companyName(), p2.companyName());
    }

    @Test
    void serviceEnsuresTrimAppliedBeforeSaveCheck() {

        UserEmail email = validEmail();

        when(repository.existsByEmail(email)).thenReturn(false);
        when(repository.save(any(Pilot.class))).thenAnswer(i -> i.getArgument(0));

        service.addPilot(
                email,
                "Test",
                validPhone(),
                validSecurity(),
                validSkills(),
                "  AIRLINE_X  ",
                "  Captain  ",
                validModels()
        );

        verify(repository).save(argThat(p ->
                p.companyName().equals("AIRLINE_X") &&
                        p.position().equals("Captain")
        ));
    }
    @Test
    void serviceCreatesFullyValidPilotObject() {

        UserEmail email = validEmail();

        when(repository.existsByEmail(email)).thenReturn(false);
        when(repository.save(any(Pilot.class)))
                .thenAnswer(i -> i.getArgument(0));

        Pilot result = service.addPilot(
                email,
                "John Doe",
                validPhone(),
                validSecurity(),
                validSkills(),
                "  AIRLINE_X  ",
                "  Captain  ",
                new CertifiedAircraftModelNames(List.of("A320", "B737"))
        );

        assertEquals("AIRLINE_X", result.companyName());
        assertEquals("Captain", result.position());
        assertEquals(2, result.certifiedAircraftModels().modelNames().size());

        verify(repository).existsByEmail(email);
        verify(repository).save(any(Pilot.class));
    }
    @Test
    void serviceExecutesFullFlowWhenEmailDoesNotExist() {

        UserEmail email = validEmail();

        when(repository.existsByEmail(email)).thenReturn(false);
        when(repository.save(any(Pilot.class)))
                .thenAnswer(i -> i.getArgument(0));

        service.addPilot(
                email,
                "John",
                validPhone(),
                validSecurity(),
                validSkills(),
                "COMPANY",
                "Captain",
                validModels()
        );

        verify(repository).existsByEmail(email);
        verify(repository).save(any(Pilot.class));
    }
    @Test
    void serviceDoesNotCallSaveWhenDuplicateEmailBranchIsTaken() {

        UserEmail email = validEmail();

        when(repository.existsByEmail(email)).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> service.addPilot(
                        email,
                        "John",
                        validPhone(),
                        validSecurity(),
                        validSkills(),
                        "COMPANY",
                        "Captain",
                        validModels()
                )
        );

        verify(repository).existsByEmail(email);
        verify(repository, never()).save(any());
    }
    @Test
    void serviceTrimBranchIsFullyCovered() {

        UserEmail email = validEmail();

        when(repository.existsByEmail(email)).thenReturn(false);
        when(repository.save(any(Pilot.class)))
                .thenAnswer(i -> i.getArgument(0));

        Pilot result = service.addPilot(
                email,
                "John",
                validPhone(),
                validSecurity(),
                validSkills(),
                "   AIR  LINE   ",
                "   First Officer   ",
                validModels()
        );

        assertEquals("AIR  LINE", result.companyName());
        assertEquals("First Officer", result.position());
    }
    @Test
    void serviceHandlesMultipleSequentialInsertions() {

        when(repository.existsByEmail(any())).thenReturn(false);
        when(repository.save(any(Pilot.class)))
                .thenAnswer(i -> i.getArgument(0));

        service.addPilot(
                new UserEmail("a@aicontrol.local"),
                "A",
                validPhone(),
                validSecurity(),
                validSkills(),
                "C1",
                "Captain",
                validModels()
        );

        service.addPilot(
                new UserEmail("b@aicontrol.local"),
                "B",
                validPhone(),
                validSecurity(),
                validSkills(),
                "C2",
                "First Officer",
                validModels()
        );

        verify(repository, times(2)).save(any());
    }

    @Test
    void servicePropagatesExceptionDuringExistsCheckAndNeverCallsSave() {

        UserEmail email = validEmail();

        when(repository.existsByEmail(email))
                .thenThrow(new RuntimeException("DB crash"));

        assertThrows(RuntimeException.class, () ->
                service.addPilot(
                        email,
                        "John",
                        validPhone(),
                        validSecurity(),
                        validSkills(),
                        "AIRLINE_X",
                        "Captain",
                        validModels()
                )
        );

        verify(repository, never()).save(any());
    }
    @Test
    void serviceThrowsWhenEmailIsNullBeforeRepositoryCall() {

        assertThrows(NullPointerException.class, () ->
                service.addPilot(
                        null,
                        "John",
                        validPhone(),
                        validSecurity(),
                        validSkills(),
                        "AIRLINE_X",
                        "Captain",
                        validModels()
                )
        );

        verify(repository, never()).existsByEmail(any());
        verify(repository, never()).save(any());
    }
    @Test
    void serviceRejectsNullModelsAndDoesNotTouchRepository() {

        UserEmail email = validEmail();

        assertThrows(NullPointerException.class, () ->
                service.addPilot(
                        email,
                        "John",
                        validPhone(),
                        validSecurity(),
                        validSkills(),
                        "AIRLINE_X",
                        "Captain",
                        null
                )
        );

        verify(repository, never()).existsByEmail(any());
        verify(repository, never()).save(any());
    }

    @Test
    void servicePropagatesExceptionFromSave() {

        UserEmail email = validEmail();

        when(repository.existsByEmail(email)).thenReturn(false);
        when(repository.save(any(Pilot.class)))
                .thenThrow(new RuntimeException("save failed"));

        assertThrows(RuntimeException.class, () ->
                service.addPilot(
                        email,
                        "John",
                        validPhone(),
                        validSecurity(),
                        validSkills(),
                        "AIRLINE_X",
                        "Captain",
                        validModels()
                )
        );

        verify(repository).existsByEmail(email);
        verify(repository).save(any());
    }
}