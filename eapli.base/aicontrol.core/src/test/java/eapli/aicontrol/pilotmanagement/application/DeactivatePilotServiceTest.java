package eapli.aicontrol.pilotmanagement.application;

import eapli.aicontrol.flightplanmanagement.repositories.FlightPlanRepository;
import eapli.aicontrol.pilotmanagement.domain.CertifiedAircraftModelNames;
import eapli.aicontrol.pilotmanagement.domain.Pilot;
import eapli.aicontrol.pilotmanagement.domain.PilotStatus;
import eapli.aicontrol.pilotmanagement.repositories.PilotRepository;
import eapli.aicontrol.usermanagement.domain.PhoneNumber;
import eapli.aicontrol.usermanagement.domain.SecurityClearance;
import eapli.aicontrol.usermanagement.domain.SkillsAssessment;
import eapli.aicontrol.usermanagement.domain.UserEmail;
import eapli.aicontrol.usermanagement.domain.UserStatus;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DeactivatePilotServiceTest {

    private static final String ATCC_EMAIL = "atcc@alsafe.com";
    private static final String COMPANY = "ALSafe";
    private static final String PILOT_EMAIL = "pilot@alsafe.com";

    private PilotRepository pilotRepository;
    private FlightPlanRepository flightPlanRepository;
    private DomainUserRepository domainUsers;
    private DeactivatePilotService service;

    @BeforeEach
    void setUp() {
        pilotRepository = mock(PilotRepository.class);
        flightPlanRepository = mock(FlightPlanRepository.class);
        domainUsers = mock(DomainUserRepository.class);
        service = new DeactivatePilotService(pilotRepository, flightPlanRepository, domainUsers);
    }

    @Test
    void deactivatePilotSuccessfully() {
        final Pilot activePilot = activePilot(PILOT_EMAIL, COMPANY);
        when(domainUsers.airTransportCompanyNameForUserEmail(ATCC_EMAIL)).thenReturn(Optional.of(COMPANY));
        when(pilotRepository.findByEmail(new UserEmail(PILOT_EMAIL))).thenReturn(Optional.of(activePilot));
        when(flightPlanRepository.existsAssignedToPilotEmail(PILOT_EMAIL)).thenReturn(false);
        when(pilotRepository.update(any(Pilot.class))).thenAnswer(inv -> inv.getArgument(0));

        final Pilot result = service.deactivatePilot(PILOT_EMAIL, ATCC_EMAIL);

        assertEquals(PilotStatus.INACTIVE, result.pilotStatus());
        verify(pilotRepository).update(any(Pilot.class));
    }

    @Test
    void deactivateRejectsWhenFlightPlansAreAssigned() {
        final Pilot activePilot = activePilot(PILOT_EMAIL, COMPANY);
        when(domainUsers.airTransportCompanyNameForUserEmail(ATCC_EMAIL)).thenReturn(Optional.of(COMPANY));
        when(pilotRepository.findByEmail(new UserEmail(PILOT_EMAIL))).thenReturn(Optional.of(activePilot));
        when(flightPlanRepository.existsAssignedToPilotEmail(PILOT_EMAIL)).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> service.deactivatePilot(PILOT_EMAIL, ATCC_EMAIL));
        verify(pilotRepository, never()).update(any());
    }

    @Test
    void deactivateRejectsWhenPilotNotFound() {
        when(domainUsers.airTransportCompanyNameForUserEmail(ATCC_EMAIL)).thenReturn(Optional.of(COMPANY));
        when(pilotRepository.findByEmail(new UserEmail(PILOT_EMAIL))).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> service.deactivatePilot(PILOT_EMAIL, ATCC_EMAIL));
        verify(pilotRepository, never()).update(any());
    }

    @Test
    void deactivateRejectsWhenPilotBelongsToAnotherCompany() {
        final Pilot activePilot = activePilot(PILOT_EMAIL, "OtherAirline");
        when(domainUsers.airTransportCompanyNameForUserEmail(ATCC_EMAIL)).thenReturn(Optional.of(COMPANY));
        when(pilotRepository.findByEmail(new UserEmail(PILOT_EMAIL))).thenReturn(Optional.of(activePilot));

        assertThrows(IllegalArgumentException.class,
                () -> service.deactivatePilot(PILOT_EMAIL, ATCC_EMAIL));
        verify(pilotRepository, never()).update(any());
    }

    @Test
    void deactivateRejectsWhenPilotAlreadyInactive() {
        final Pilot inactivePilot = activePilot(PILOT_EMAIL, COMPANY);
        inactivePilot.deactivate();
        when(domainUsers.airTransportCompanyNameForUserEmail(ATCC_EMAIL)).thenReturn(Optional.of(COMPANY));
        when(pilotRepository.findByEmail(new UserEmail(PILOT_EMAIL))).thenReturn(Optional.of(inactivePilot));

        assertThrows(IllegalArgumentException.class,
                () -> service.deactivatePilot(PILOT_EMAIL, ATCC_EMAIL));
        verify(pilotRepository, never()).update(any());
    }

    @Test
    void deactivateRejectsWhenCollaboratorHasNoCompanyScope() {
        when(domainUsers.airTransportCompanyNameForUserEmail(ATCC_EMAIL)).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class,
                () -> service.deactivatePilot(PILOT_EMAIL, ATCC_EMAIL));
        verify(pilotRepository, never()).findByEmail(any());
    }

    @Test
    void deactivateRejectsWhenPilotEmailMissing() {
        assertThrows(IllegalArgumentException.class,
                () -> service.deactivatePilot(null, ATCC_EMAIL));
        assertThrows(IllegalArgumentException.class,
                () -> service.deactivatePilot("   ", ATCC_EMAIL));
        verify(pilotRepository, never()).findByEmail(any());
    }

    @Test
    void deactivateRejectsWhenCollaboratorEmailMissing() {
        assertThrows(IllegalArgumentException.class,
                () -> service.deactivatePilot(PILOT_EMAIL, null));
        assertThrows(IllegalArgumentException.class,
                () -> service.deactivatePilot(PILOT_EMAIL, "   "));
        verify(domainUsers, never()).airTransportCompanyNameForUserEmail(any());
    }

    @Test
    void deactivateTrimsCollaboratorEmailBeforeResolvingCompany() {
        final Pilot activePilot = activePilot(PILOT_EMAIL, COMPANY);
        when(domainUsers.airTransportCompanyNameForUserEmail(ATCC_EMAIL)).thenReturn(Optional.of(COMPANY));
        when(pilotRepository.findByEmail(new UserEmail(PILOT_EMAIL))).thenReturn(Optional.of(activePilot));
        when(flightPlanRepository.existsAssignedToPilotEmail(PILOT_EMAIL)).thenReturn(false);
        when(pilotRepository.update(any(Pilot.class))).thenAnswer(inv -> inv.getArgument(0));

        service.deactivatePilot(PILOT_EMAIL, "  atcc@alsafe.com  ");

        verify(domainUsers).airTransportCompanyNameForUserEmail(ATCC_EMAIL);
    }

    @Test
    void deactivateMatchesCompanyNameCaseInsensitively() {
        final Pilot activePilot = activePilot(PILOT_EMAIL, "alsafe");
        when(domainUsers.airTransportCompanyNameForUserEmail(ATCC_EMAIL)).thenReturn(Optional.of("ALSAFE"));
        when(pilotRepository.findByEmail(new UserEmail(PILOT_EMAIL))).thenReturn(Optional.of(activePilot));
        when(flightPlanRepository.existsAssignedToPilotEmail(PILOT_EMAIL)).thenReturn(false);
        when(pilotRepository.update(any(Pilot.class))).thenAnswer(inv -> inv.getArgument(0));

        final Pilot result = service.deactivatePilot(PILOT_EMAIL, ATCC_EMAIL);

        assertEquals(PilotStatus.INACTIVE, result.pilotStatus());
    }

    @Test
    void deactivateTrimsAndNormalizesPilotEmail() {
        final Pilot activePilot = activePilot(PILOT_EMAIL, COMPANY);
        when(domainUsers.airTransportCompanyNameForUserEmail(ATCC_EMAIL)).thenReturn(Optional.of(COMPANY));
        when(pilotRepository.findByEmail(new UserEmail(PILOT_EMAIL))).thenReturn(Optional.of(activePilot));
        when(flightPlanRepository.existsAssignedToPilotEmail(PILOT_EMAIL)).thenReturn(false);
        when(pilotRepository.update(any(Pilot.class))).thenAnswer(inv -> inv.getArgument(0));

        service.deactivatePilot("  PILOT@ALSAFE.COM  ", ATCC_EMAIL);

        verify(flightPlanRepository).existsAssignedToPilotEmail(PILOT_EMAIL);
    }

    @Test
    void constructorRejectsNullDependencies() {
        assertThrows(NullPointerException.class,
                () -> new DeactivatePilotService(null, flightPlanRepository, domainUsers));
        assertThrows(NullPointerException.class,
                () -> new DeactivatePilotService(pilotRepository, null, domainUsers));
        assertThrows(NullPointerException.class,
                () -> new DeactivatePilotService(pilotRepository, flightPlanRepository, null));
    }

    private static Pilot activePilot(final String email, final String company) {
        return new Pilot(
                new UserEmail(email),
                "Pilot Name",
                new PhoneNumber("912345678"),
                new SecurityClearance(LocalDate.now().plusYears(1)),
                new SkillsAssessment(LocalDate.now().minusYears(1)),
                UserStatus.ACTIVE,
                company,
                "Captain",
                new CertifiedAircraftModelNames(List.of("A320")),
                PilotStatus.ACTIVE);
    }
}
