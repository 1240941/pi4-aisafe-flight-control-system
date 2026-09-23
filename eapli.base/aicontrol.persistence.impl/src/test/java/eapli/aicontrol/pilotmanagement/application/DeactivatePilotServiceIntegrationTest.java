package eapli.aicontrol.pilotmanagement.application;

import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.PlanStatus;
import eapli.aicontrol.flightplanmanagement.domain.PlanTestStatus;
import eapli.aicontrol.persistence.impl.inmemory.InMemoryDomainUserRepository;
import eapli.aicontrol.persistence.impl.inmemory.InMemoryFlightPlanRepository;
import eapli.aicontrol.persistence.impl.inmemory.InMemoryPilotRepository;
import eapli.aicontrol.pilotmanagement.domain.CertifiedAircraftModelNames;
import eapli.aicontrol.pilotmanagement.domain.Pilot;
import eapli.aicontrol.pilotmanagement.domain.PilotStatus;
import eapli.aicontrol.usermanagement.domain.AirTransportCompanyCollaborator;
import eapli.aicontrol.usermanagement.domain.PhoneNumber;
import eapli.aicontrol.usermanagement.domain.SecurityClearance;
import eapli.aicontrol.usermanagement.domain.SkillsAssessment;
import eapli.aicontrol.usermanagement.domain.UserEmail;
import eapli.aicontrol.usermanagement.domain.UserStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * US077 end-to-end service test with in-memory repositories.
 */
class DeactivatePilotServiceIntegrationTest {

    private static final String ATCC_EMAIL = "atcc@aisafe.com";
    private static final String COMPANY = "AISafe";
    private static final String PILOT_EMAIL = "pilot@aisafe.com";

    private InMemoryPilotRepository pilotRepository;
    private InMemoryFlightPlanRepository flightPlanRepository;
    private InMemoryDomainUserRepository domainUsers;
    private DeactivatePilotService service;

    @BeforeEach
    void setUp() {
        pilotRepository = new InMemoryPilotRepository();
        flightPlanRepository = new InMemoryFlightPlanRepository();
        domainUsers = new InMemoryDomainUserRepository();
        service = new DeactivatePilotService(pilotRepository, flightPlanRepository, domainUsers);

        domainUsers.save(new AirTransportCompanyCollaborator(
                new UserEmail(ATCC_EMAIL),
                "ATCC User",
                new PhoneNumber("912345678"),
                new SecurityClearance(LocalDate.now().plusYears(1)),
                new SkillsAssessment(LocalDate.now().minusMonths(1)),
                UserStatus.ACTIVE,
                COMPANY,
                "Operations"));
    }

    @Test
    void deactivatePersistsInactiveStatusWhenNoAssignedPlans() {
        pilotRepository.save(activePilot());

        final Pilot result = service.deactivatePilot(PILOT_EMAIL, ATCC_EMAIL);

        assertEquals(PilotStatus.INACTIVE, result.pilotStatus());
        assertEquals(PilotStatus.INACTIVE,
                pilotRepository.findByEmail(new UserEmail(PILOT_EMAIL)).orElseThrow().pilotStatus());
    }

    @Test
    void deactivateRejectsWhenRegisteredFlightPlanAssigned() {
        pilotRepository.save(activePilot());
        flightPlanRepository.saveRegistered(new FlightPlan(
                "AI0771",
                "AI101",
                "CS-AIS01",
                LocalDateTime.of(2026, 6, 1, 14, 0),
                3500,
                PILOT_EMAIL,
                PlanStatus.DRAFT,
                PlanTestStatus.NOT_TESTED));

        assertThrows(IllegalArgumentException.class,
                () -> service.deactivatePilot(PILOT_EMAIL, ATCC_EMAIL));
        assertEquals(PilotStatus.ACTIVE,
                pilotRepository.findByEmail(new UserEmail(PILOT_EMAIL)).orElseThrow().pilotStatus());
    }

    private static Pilot activePilot() {
        return new Pilot(
                new UserEmail(PILOT_EMAIL),
                "Pilot Name",
                new PhoneNumber("912345678"),
                new SecurityClearance(LocalDate.now().plusYears(1)),
                new SkillsAssessment(LocalDate.now().minusYears(1)),
                UserStatus.ACTIVE,
                COMPANY,
                "Captain",
                new CertifiedAircraftModelNames(List.of("A320")),
                PilotStatus.ACTIVE);
    }
}
