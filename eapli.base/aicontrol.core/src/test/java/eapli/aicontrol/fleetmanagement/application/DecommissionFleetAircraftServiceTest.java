package eapli.aicontrol.fleetmanagement.application;

import eapli.aicontrol.fleetmanagement.domain.FleetAircraft;
import eapli.aicontrol.fleetmanagement.domain.OperationalStatus;
import eapli.aicontrol.fleetmanagement.repositories.FleetAircraftRepository;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DecommissionFleetAircraftServiceTest {

    @Test
    void decommissionUpdatesStatusAndSavesWhenNoPendingFlights() {
        final FleetAircraftRepository fleet = mock(FleetAircraftRepository.class);
        final DomainUserRepository users = mock(DomainUserRepository.class);
        final FleetAircraft aircraft = new FleetAircraft("CS-TST", "AISafe", "A320", "Airbus", 180,
                LocalDate.of(2018, 1, 1), OperationalStatus.ACTIVE,
                "PT", "V2500", "International Aero Engines", 180, 0, 0);

        when(users.airTransportCompanyNameForUserEmail("atcc@aisafe.com")).thenReturn(Optional.of("AISafe"));
        when(fleet.findByRegistrationAndCompany("CS-TST", "AISafe")).thenReturn(Optional.of(aircraft));
        when(fleet.hasPendingFlightsFor("CS-TST", "AISafe")).thenReturn(false);

        final DecommissionFleetAircraftService svc = new DecommissionFleetAircraftService(fleet, users);
        final FleetAircraft result = svc.decommissionMyCompanyAircraft("atcc@aisafe.com", "CS-TST");

        assertEquals(OperationalStatus.RETIRED, result.operationalStatus());
        verify(fleet).save(aircraft);
    }

    @Test
    void decommissionRejectsWhenNoCompanyScope() {
        final FleetAircraftRepository fleet = mock(FleetAircraftRepository.class);
        final DomainUserRepository users = mock(DomainUserRepository.class);
        when(users.airTransportCompanyNameForUserEmail("atcc@aisafe.com")).thenReturn(Optional.empty());

        final DecommissionFleetAircraftService svc = new DecommissionFleetAircraftService(fleet, users);
        assertThrows(IllegalStateException.class, () -> svc.decommissionMyCompanyAircraft("atcc@aisafe.com", "CS-TST"));
    }

    @Test
    void decommissionRejectsWhenAircraftNotInCollaboratorCompany() {
        final FleetAircraftRepository fleet = mock(FleetAircraftRepository.class);
        final DomainUserRepository users = mock(DomainUserRepository.class);
        when(users.airTransportCompanyNameForUserEmail("atcc@aisafe.com")).thenReturn(Optional.of("AISafe"));
        when(fleet.findByRegistrationAndCompany("CS-TST", "AISafe")).thenReturn(Optional.empty());

        final DecommissionFleetAircraftService svc = new DecommissionFleetAircraftService(fleet, users);
        assertThrows(IllegalArgumentException.class, () -> svc.decommissionMyCompanyAircraft("atcc@aisafe.com", "CS-TST"));
    }

    @Test
    void decommissionRejectsWhenPendingFlightsExist() {
        final FleetAircraftRepository fleet = mock(FleetAircraftRepository.class);
        final DomainUserRepository users = mock(DomainUserRepository.class);
        final FleetAircraft aircraft = new FleetAircraft("CS-TST", "AISafe", "A320", "Airbus", 180,
                LocalDate.of(2018, 1, 1), OperationalStatus.ACTIVE,
                "PT", "V2500", "International Aero Engines", 180, 0, 0);

        when(users.airTransportCompanyNameForUserEmail("atcc@aisafe.com")).thenReturn(Optional.of("AISafe"));
        when(fleet.findByRegistrationAndCompany("CS-TST", "AISafe")).thenReturn(Optional.of(aircraft));
        when(fleet.hasPendingFlightsFor("CS-TST", "AISafe")).thenReturn(true);

        final DecommissionFleetAircraftService svc = new DecommissionFleetAircraftService(fleet, users);
        assertThrows(IllegalStateException.class, () -> svc.decommissionMyCompanyAircraft("atcc@aisafe.com", "CS-TST"));
        verify(fleet, never()).save(any());
    }

    @Test
    void decommissionRejectsWhenAlreadyRetired() {
        final FleetAircraftRepository fleet = mock(FleetAircraftRepository.class);
        final DomainUserRepository users = mock(DomainUserRepository.class);
        final FleetAircraft aircraft = new FleetAircraft("CS-TST", "AISafe", "A320", "Airbus", 180,
                LocalDate.of(2018, 1, 1), OperationalStatus.RETIRED,
                "PT", "V2500", "International Aero Engines", 180, 0, 0);

        when(users.airTransportCompanyNameForUserEmail("atcc@aisafe.com")).thenReturn(Optional.of("AISafe"));
        when(fleet.findByRegistrationAndCompany("CS-TST", "AISafe")).thenReturn(Optional.of(aircraft));

        final DecommissionFleetAircraftService svc = new DecommissionFleetAircraftService(fleet, users);
        assertThrows(IllegalStateException.class, () -> svc.decommissionMyCompanyAircraft("atcc@aisafe.com", "CS-TST"));
        verify(fleet, never()).hasPendingFlightsFor(anyString(), anyString());
        verify(fleet, never()).save(any());
    }

    @Test
    void decommissionRejectsBlankRegistration() {
        final FleetAircraftRepository fleet = mock(FleetAircraftRepository.class);
        final DomainUserRepository users = mock(DomainUserRepository.class);
        final DecommissionFleetAircraftService svc = new DecommissionFleetAircraftService(fleet, users);
        assertThrows(IllegalArgumentException.class, () -> svc.decommissionMyCompanyAircraft("atcc@aisafe.com", "  "));
        verify(fleet, never()).findByRegistrationAndCompany(anyString(), anyString());
    }
}
