package eapli.aicontrol.airportmanagement.application;

import eapli.aicontrol.aircontrolareamanagement.domain.AirControlArea;
import eapli.aicontrol.airportmanagement.domain.Airport;
import eapli.aicontrol.airportmanagement.domain.AirportCoordinates;
import eapli.aicontrol.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aicontrol.airportmanagement.repositories.AirportRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.eq;

class RegisterAirportServiceTest {

    @Test
    void registerSavesWhenCodesAreUniqueAndCoordinatesInsideArea() {
        final AirportRepository airportRepository = mock(AirportRepository.class);
        final AirControlAreaRepository areaRepository = mock(AirControlAreaRepository.class);
        final RegisterAirportService service = new RegisterAirportService(airportRepository, areaRepository);
        final AirportCoordinates coordinates = new AirportCoordinates(41.1579, -8.6291);
        final AirControlArea area = new AirControlArea("PT_NORTH", 40.0, -9.0, 42.0, -7.0);
        final Airport expected = new Airport("Porto Airport", "Maia", "OPO", "LPPR", coordinates, 69.0, "PT_NORTH", "PT");

        when(airportRepository.existsByIataCode("OPO")).thenReturn(false);
        when(airportRepository.existsByIcaoCode("LPPR")).thenReturn(false);
        when(areaRepository.findByAreaCode("PT_NORTH")).thenReturn(Optional.of(area));
        when(airportRepository.save(any(Airport.class))).thenReturn(expected);

        final Airport result = service.registerAirport(
                "Porto Airport", "Maia", "OPO", "LPPR", coordinates, 69.0, "PT_NORTH", "PT");

        assertSame(expected, result);
        verify(airportRepository).save(any(Airport.class));
    }

    @Test
    void registerNormalizesCodesAndAreaBeforeLookup() {
        final AirportRepository airportRepository = mock(AirportRepository.class);
        final AirControlAreaRepository areaRepository = mock(AirControlAreaRepository.class);
        final RegisterAirportService service = new RegisterAirportService(airportRepository, areaRepository);
        final AirportCoordinates coordinates = new AirportCoordinates(41.1579, -8.6291);
        final AirControlArea area = new AirControlArea("PT_NORTH", 40.0, -9.0, 42.0, -7.0);

        when(airportRepository.existsByIataCode("OPO")).thenReturn(false);
        when(airportRepository.existsByIcaoCode("LPPR")).thenReturn(false);
        when(areaRepository.findByAreaCode("PT_NORTH")).thenReturn(Optional.of(area));
        when(airportRepository.save(any(Airport.class))).thenAnswer(inv -> inv.getArgument(0));

        service.registerAirport("Porto Airport", "Maia", "opo", "lppr", coordinates, 69.0, " PT_NORTH ");

        verify(airportRepository).existsByIataCode(eq("OPO"));
        verify(airportRepository).existsByIcaoCode(eq("LPPR"));
        verify(areaRepository).findByAreaCode(eq("PT_NORTH"));
    }

    @Test
    void registerRejectsDuplicateIataCode() {
        final AirportRepository airportRepository = mock(AirportRepository.class);
        final AirControlAreaRepository areaRepository = mock(AirControlAreaRepository.class);
        final RegisterAirportService service = new RegisterAirportService(airportRepository, areaRepository);
        final AirportCoordinates coordinates = new AirportCoordinates(41.1579, -8.6291);

        when(airportRepository.existsByIataCode("OPO")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> service.registerAirport(
                "Porto Airport", "Maia", "OPO", "LPPR", coordinates, 69.0, "PT_NORTH"));
        verify(airportRepository, never()).save(any());
    }

    @Test
    void registerRejectsDuplicateIcaoCode() {
        final AirportRepository airportRepository = mock(AirportRepository.class);
        final AirControlAreaRepository areaRepository = mock(AirControlAreaRepository.class);
        final RegisterAirportService service = new RegisterAirportService(airportRepository, areaRepository);
        final AirportCoordinates coordinates = new AirportCoordinates(41.1579, -8.6291);

        when(airportRepository.existsByIataCode("OPO")).thenReturn(false);
        when(airportRepository.existsByIcaoCode("LPPR")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> service.registerAirport(
                "Porto Airport", "Maia", "OPO", "LPPR", coordinates, 69.0, "PT_NORTH"));
        verify(airportRepository, never()).save(any());
    }

    @Test
    void registerRejectsWhenAreaDoesNotExist() {
        final AirportRepository airportRepository = mock(AirportRepository.class);
        final AirControlAreaRepository areaRepository = mock(AirControlAreaRepository.class);
        final RegisterAirportService service = new RegisterAirportService(airportRepository, areaRepository);
        final AirportCoordinates coordinates = new AirportCoordinates(41.1579, -8.6291);

        when(airportRepository.existsByIataCode("OPO")).thenReturn(false);
        when(airportRepository.existsByIcaoCode("LPPR")).thenReturn(false);
        when(areaRepository.findByAreaCode("PT_NORTH")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> service.registerAirport(
                "Porto Airport", "Maia", "OPO", "LPPR", coordinates, 69.0, "PT_NORTH"));
        verify(airportRepository, never()).save(any());
    }

    @Test
    void registerRejectsWhenCoordinatesAreOutsideArea() {
        final AirportRepository airportRepository = mock(AirportRepository.class);
        final AirControlAreaRepository areaRepository = mock(AirControlAreaRepository.class);
        final RegisterAirportService service = new RegisterAirportService(airportRepository, areaRepository);
        final AirportCoordinates coordinates = new AirportCoordinates(39.0, -8.6291);
        final AirControlArea area = new AirControlArea("PT_NORTH", 40.0, -9.0, 42.0, -7.0);

        when(airportRepository.existsByIataCode("OPO")).thenReturn(false);
        when(airportRepository.existsByIcaoCode("LPPR")).thenReturn(false);
        when(areaRepository.findByAreaCode("PT_NORTH")).thenReturn(Optional.of(area));

        assertThrows(IllegalArgumentException.class, () -> service.registerAirport(
                "Porto Airport", "Maia", "OPO", "LPPR", coordinates, 69.0, "PT_NORTH"));
        verify(airportRepository, never()).save(any());
    }

    @Test
    void registerRejectsBlankAreaCode() {
        final AirportRepository airportRepository = mock(AirportRepository.class);
        final AirControlAreaRepository areaRepository = mock(AirControlAreaRepository.class);
        final RegisterAirportService service = new RegisterAirportService(airportRepository, areaRepository);
        final AirportCoordinates coordinates = new AirportCoordinates(41.1579, -8.6291);

        assertThrows(IllegalArgumentException.class, () -> service.registerAirport(
                "Porto Airport", "Maia", "OPO", "LPPR", coordinates, 69.0, " "));
        verify(airportRepository, never()).save(any());
    }

    @Test
    void registerRejectsBlankCodesBeforeRepositoryChecks() {
        final AirportRepository airportRepository = mock(AirportRepository.class);
        final AirControlAreaRepository areaRepository = mock(AirControlAreaRepository.class);
        final RegisterAirportService service = new RegisterAirportService(airportRepository, areaRepository);
        final AirportCoordinates coordinates = new AirportCoordinates(41.1579, -8.6291);

        assertThrows(IllegalArgumentException.class, () -> service.registerAirport(
                "Porto Airport", "Maia", " ", "LPPR", coordinates, 69.0, "PT_NORTH"));
        assertThrows(IllegalArgumentException.class, () -> service.registerAirport(
                "Porto Airport", "Maia", "OPO", " ", coordinates, 69.0, "PT_NORTH"));
        verify(airportRepository, never()).existsByIataCode(any());
        verify(airportRepository, never()).save(any());
    }

    @Test
    void registerRejectsBlankCountryId() {
        final AirportRepository airportRepository = mock(AirportRepository.class);
        final AirControlAreaRepository areaRepository = mock(AirControlAreaRepository.class);
        final RegisterAirportService service = new RegisterAirportService(airportRepository, areaRepository);
        final AirportCoordinates coordinates = new AirportCoordinates(41.1579, -8.6291);

        assertThrows(IllegalArgumentException.class, () -> service.registerAirport(
                "Porto Airport", "Maia", "OPO", "LPPR", coordinates, 69.0, "PT_NORTH", " "));
        verify(airportRepository, never()).save(any());
    }

    @Test
    void registerRejectsBlankAirportName() {
        final AirportRepository airportRepository = mock(AirportRepository.class);
        final AirControlAreaRepository areaRepository = mock(AirControlAreaRepository.class);
        final RegisterAirportService service = new RegisterAirportService(airportRepository, areaRepository);
        final AirportCoordinates coordinates = new AirportCoordinates(41.1579, -8.6291);

        assertThrows(IllegalArgumentException.class, () -> service.registerAirport(
                " ", "Maia", "OPO", "LPPR", coordinates, 69.0, "PT_NORTH", "PT"));
        verify(airportRepository, never()).save(any());
    }

    @Test
    void registerRejectsBlankCityName() {
        final AirportRepository airportRepository = mock(AirportRepository.class);
        final AirControlAreaRepository areaRepository = mock(AirControlAreaRepository.class);
        final RegisterAirportService service = new RegisterAirportService(airportRepository, areaRepository);
        final AirportCoordinates coordinates = new AirportCoordinates(41.1579, -8.6291);

        assertThrows(IllegalArgumentException.class, () -> service.registerAirport(
                "Porto Airport", " ", "OPO", "LPPR", coordinates, 69.0, "PT_NORTH", "PT"));
        verify(airportRepository, never()).save(any());
    }

    @Test
    void registerRejectsNegativeElevation() {
        final AirportRepository airportRepository = mock(AirportRepository.class);
        final AirControlAreaRepository areaRepository = mock(AirControlAreaRepository.class);
        final RegisterAirportService service = new RegisterAirportService(airportRepository, areaRepository);
        final AirportCoordinates coordinates = new AirportCoordinates(41.1579, -8.6291);

        assertThrows(IllegalArgumentException.class, () -> service.registerAirport(
                "Porto Airport", "Maia", "OPO", "LPPR", coordinates, -10.0, "PT_NORTH", "PT"));
        verify(airportRepository, never()).save(any());
    }

    @Test
    void registerRejectsNullCoordinates() {
        final AirportRepository airportRepository = mock(AirportRepository.class);
        final AirControlAreaRepository areaRepository = mock(AirControlAreaRepository.class);
        final RegisterAirportService service = new RegisterAirportService(airportRepository, areaRepository);

        assertThrows(IllegalArgumentException.class, () -> service.registerAirport(
                "Porto Airport", "Maia", "OPO", "LPPR", null, 69.0, "PT_NORTH", "PT"));
        verify(airportRepository, never()).save(any());
    }

    @Test
    void registerRejectsCoordinatesOnAreaBoundaryIfOutside() {
        final AirportRepository airportRepository = mock(AirportRepository.class);
        final AirControlAreaRepository areaRepository = mock(AirControlAreaRepository.class);
        final RegisterAirportService service = new RegisterAirportService(airportRepository, areaRepository);
        final AirportCoordinates coordinates = new AirportCoordinates(42.1, -7.0); // slightly outside max latitude
        final AirControlArea area = new AirControlArea("PT_NORTH", 40.0, -9.0, 42.0, -7.0);

        when(airportRepository.existsByIataCode("OPO")).thenReturn(false);
        when(airportRepository.existsByIcaoCode("LPPR")).thenReturn(false);
        when(areaRepository.findByAreaCode("PT_NORTH")).thenReturn(Optional.of(area));

        assertThrows(IllegalArgumentException.class, () -> service.registerAirport(
                "Porto Airport", "Maia", "OPO", "LPPR", coordinates, 69.0, "PT_NORTH"));
        verify(airportRepository, never()).save(any());
    }
}
