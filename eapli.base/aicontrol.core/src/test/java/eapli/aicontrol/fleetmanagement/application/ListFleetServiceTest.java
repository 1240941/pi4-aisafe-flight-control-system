package eapli.aicontrol.fleetmanagement.application;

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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ListFleetServiceTest {

    @Test
    void listFleetResolvesCompanyAndLoadsFleet() {
        final FleetAircraftRepository fleet = mock(FleetAircraftRepository.class);
        final DomainUserRepository domain = mock(DomainUserRepository.class);
        when(domain.airTransportCompanyNameForUserEmail("u@ex.com")).thenReturn(Optional.of("ALSafe"));
        final FleetAircraft row = new FleetAircraft("CS-1", "ALSafe", "737-800", "Boeing", 189,
                LocalDate.now(), OperationalStatus.ACTIVE,
                "PT", "CFM56-7B", "CFM International", 189, 0, 0);
        when(fleet.listByCompany("ALSafe")).thenReturn(List.of(row));

        final ListFleetService svc = new ListFleetService(fleet, domain);
        final List<FleetAircraft> result = svc.listMyFleet("u@ex.com");

        assertEquals(1, result.size());
        verify(fleet).listByCompany("ALSafe");
    }

    @Test
    void listFleetFailsWhenNoCompanyScope() {
        final FleetAircraftRepository fleet = mock(FleetAircraftRepository.class);
        final DomainUserRepository domain = mock(DomainUserRepository.class);
        when(domain.airTransportCompanyNameForUserEmail("x@ex.com")).thenReturn(Optional.empty());

        final ListFleetService svc = new ListFleetService(fleet, domain);
        assertThrows(IllegalStateException.class, () -> svc.listMyFleet("x@ex.com"));
    }

    @Test
    void filtersDelegateToRepositoryWithResolvedCompany() {
        final FleetAircraftRepository fleet = mock(FleetAircraftRepository.class);
        final DomainUserRepository domain = mock(DomainUserRepository.class);
        when(domain.airTransportCompanyNameForUserEmail("u@co.pt")).thenReturn(Optional.of("Co"));

        final ListFleetService svc = new ListFleetService(fleet, domain);
        svc.listMyFleetByModel("u@co.pt", "A320");
        svc.listMyFleetByMaker("u@co.pt", "Airbus");
        svc.listMyFleetByCapacity("u@co.pt", 180);
        svc.listMyFleetByAgeYears("u@co.pt", 10);

        verify(fleet).listByCompanyAndModel("Co", "A320");
        verify(fleet).listByCompanyAndMaker("Co", "Airbus");
        verify(fleet).listByCompanyAndCapacity("Co", 180);
        verify(fleet).listByCompanyAndAgeYears("Co", 10);
    }

    @Test
    void rejectsBlankEmailForFilters() {
        final FleetAircraftRepository fleet = mock(FleetAircraftRepository.class);
        final DomainUserRepository domain = mock(DomainUserRepository.class);
        final ListFleetService svc = new ListFleetService(fleet, domain);
        assertThrows(IllegalArgumentException.class, () -> svc.listMyFleet("  "));
    }
}
