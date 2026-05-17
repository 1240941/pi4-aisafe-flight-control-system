package eapli.aicontrol.fleetmanagement.application;

import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftModel;
import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftType;
import eapli.aicontrol.aircraftmodelmanagement.domain.CertifiedEngineReference;
import eapli.aicontrol.aircraftmodelmanagement.repositories.AircraftModelRepository;
import eapli.aicontrol.fleetmanagement.domain.FleetAircraft;
import eapli.aicontrol.fleetmanagement.domain.OperationalStatus;
import eapli.aicontrol.fleetmanagement.repositories.FleetAircraftRepository;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AddAircraftToFleetServiceTest {

    private static AircraftModel model737() {
        return new AircraftModel("737-800", "Boeing", AircraftType.PASSENGER,
                189, 26_020, 5_765, 41_413, 79_015, 66_361,
                0.78, 0.03, 124.6, 12_500, 850,
                List.of(new CertifiedEngineReference("CFM56-7B", "CFM International")));
    }

    @Test
    void addSavesWhenModelAndEngineMatchAndRegistrationFree() {
        final FleetAircraftRepository fleet = mock(FleetAircraftRepository.class);
        final AircraftModelRepository models = mock(AircraftModelRepository.class);
        final DomainUserRepository users = mock(DomainUserRepository.class);

        when(users.airTransportCompanyNameForUserEmail("atcc@alsafe.com")).thenReturn(Optional.of("AISafe"));
        when(fleet.existsByRegistration("CS-NEW")).thenReturn(false);
        when(models.findByNameAndManufacturer("737-800", "Boeing")).thenReturn(Optional.of(model737()));
        when(fleet.save(any(FleetAircraft.class))).thenAnswer(inv -> inv.getArgument(0));

        final AddAircraftToFleetService svc = new AddAircraftToFleetService(fleet, models, users);
        final FleetAircraft result = svc.addAircraftToMyCompanyFleet(
                "atcc@alsafe.com",
                "CS-NEW",
                "737-800",
                "Boeing",
                LocalDate.of(2019, 2, 2),
                OperationalStatus.ACTIVE,
                "US",
                "CFM56-7B",
                "CFM International",
                180,
                9,
                0);

        assertEquals("CS-NEW", result.registration());
        assertEquals("AISafe", result.companyName());
        assertEquals(189, result.totalPassengerSeatsConfigured());
        verify(fleet).save(any(FleetAircraft.class));
    }

    @Test
    void addRejectsDuplicateRegistrationGlobally() {
        final FleetAircraftRepository fleet = mock(FleetAircraftRepository.class);
        final AircraftModelRepository models = mock(AircraftModelRepository.class);
        final DomainUserRepository users = mock(DomainUserRepository.class);
        when(users.airTransportCompanyNameForUserEmail("a@x.com")).thenReturn(Optional.of("Co"));
        when(fleet.existsByRegistration("DUPE")).thenReturn(true);

        final AddAircraftToFleetService svc = new AddAircraftToFleetService(fleet, models, users);
        assertThrows(IllegalArgumentException.class, () -> svc.addAircraftToMyCompanyFleet(
                "a@x.com", "DUPE", "737-800", "Boeing",
                LocalDate.now(), OperationalStatus.ACTIVE, "PT",
                "CFM56-7B", "CFM International", 10, 0, 0));
    }

    @Test
    void addRejectsWhenModelMissing() {
        final FleetAircraftRepository fleet = mock(FleetAircraftRepository.class);
        final AircraftModelRepository models = mock(AircraftModelRepository.class);
        final DomainUserRepository users = mock(DomainUserRepository.class);
        when(users.airTransportCompanyNameForUserEmail("a@x.com")).thenReturn(Optional.of("Co"));
        when(fleet.existsByRegistration("X")).thenReturn(false);
        when(models.findByNameAndManufacturer("Nope", "Boeing")).thenReturn(Optional.empty());

        final AddAircraftToFleetService svc = new AddAircraftToFleetService(fleet, models, users);
        assertThrows(IllegalArgumentException.class, () -> svc.addAircraftToMyCompanyFleet(
                "a@x.com", "X", "Nope", "Boeing",
                LocalDate.now(), OperationalStatus.ACTIVE, "PT",
                "CFM56-7B", "CFM International", 10, 0, 0));
    }

    @Test
    void addRejectsWhenEngineNotCertifiedForModel() {
        final FleetAircraftRepository fleet = mock(FleetAircraftRepository.class);
        final AircraftModelRepository models = mock(AircraftModelRepository.class);
        final DomainUserRepository users = mock(DomainUserRepository.class);
        when(users.airTransportCompanyNameForUserEmail("a@x.com")).thenReturn(Optional.of("Co"));
        when(fleet.existsByRegistration("X")).thenReturn(false);
        when(models.findByNameAndManufacturer("737-800", "Boeing")).thenReturn(Optional.of(model737()));

        final AddAircraftToFleetService svc = new AddAircraftToFleetService(fleet, models, users);
        assertThrows(IllegalArgumentException.class, () -> svc.addAircraftToMyCompanyFleet(
                "a@x.com", "X", "737-800", "Boeing",
                LocalDate.now(), OperationalStatus.ACTIVE, "PT",
                "OtherEngine", "OtherMaker", 10, 0, 0));
    }

    @Test
    void addRejectsWithoutCompanyScope() {
        final FleetAircraftRepository fleet = mock(FleetAircraftRepository.class);
        final AircraftModelRepository models = mock(AircraftModelRepository.class);
        final DomainUserRepository users = mock(DomainUserRepository.class);
        when(users.airTransportCompanyNameForUserEmail("a@x.com")).thenReturn(Optional.empty());

        final AddAircraftToFleetService svc = new AddAircraftToFleetService(fleet, models, users);
        assertThrows(IllegalStateException.class, () -> svc.addAircraftToMyCompanyFleet(
                "a@x.com", "X", "737-800", "Boeing",
                LocalDate.now(), OperationalStatus.ACTIVE, "PT",
                "CFM56-7B", "CFM International", 10, 0, 0));
    }

    @Test
    void addRejectsBlankRegistration() {
        final AddAircraftToFleetService svc = new AddAircraftToFleetService(
                mock(FleetAircraftRepository.class), mock(AircraftModelRepository.class), mock(DomainUserRepository.class));
        assertThrows(IllegalArgumentException.class, () -> svc.addAircraftToMyCompanyFleet(
                "a@x.com", "  ", "737-800", "Boeing",
                LocalDate.now(), OperationalStatus.ACTIVE, "PT",
                "CFM56-7B", "CFM International", 10, 0, 0));
    }

    @Test
    void addPropagatesDomainErrorWhenSeatConfigurationExceedsModelCapacity() {
        final FleetAircraftRepository fleet = mock(FleetAircraftRepository.class);
        final AircraftModelRepository models = mock(AircraftModelRepository.class);
        final DomainUserRepository users = mock(DomainUserRepository.class);
        when(users.airTransportCompanyNameForUserEmail("a@x.com")).thenReturn(Optional.of("Co"));
        when(fleet.existsByRegistration("X")).thenReturn(false);
        when(models.findByNameAndManufacturer("737-800", "Boeing")).thenReturn(Optional.of(model737()));

        final AddAircraftToFleetService svc = new AddAircraftToFleetService(fleet, models, users);
        assertThrows(IllegalArgumentException.class, () -> svc.addAircraftToMyCompanyFleet(
                "a@x.com", "X", "737-800", "Boeing",
                LocalDate.now(), OperationalStatus.ACTIVE, "PT",
                "CFM56-7B", "CFM International", 200, 0, 0));
    }

    @Test
    void addRejectsBlankCollaboratorEmail() {
        final AddAircraftToFleetService svc = new AddAircraftToFleetService(
                mock(FleetAircraftRepository.class), mock(AircraftModelRepository.class), mock(DomainUserRepository.class));
        assertThrows(IllegalArgumentException.class, () -> svc.addAircraftToMyCompanyFleet(
                " ",
                "X", "737-800", "Boeing",
                LocalDate.now(), OperationalStatus.ACTIVE, "PT",
                "CFM56-7B", "CFM International", 10, 0, 0));
    }
}
