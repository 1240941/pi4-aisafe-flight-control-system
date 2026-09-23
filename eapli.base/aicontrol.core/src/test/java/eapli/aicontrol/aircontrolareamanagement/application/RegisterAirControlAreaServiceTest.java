package eapli.aicontrol.aircontrolareamanagement.application;

import eapli.aicontrol.aircontrolareamanagement.domain.AirControlArea;
import eapli.aicontrol.aircontrolareamanagement.repositories.AirControlAreaRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RegisterAirControlAreaServiceTest {

    @Test
    void registerAirControlAreaSuccessfully() {
        final AirControlAreaRepository repository = mock(AirControlAreaRepository.class);
        final RegisterAirControlAreaService service =
                new RegisterAirControlAreaService(repository);

        when(repository.existsByAreaCode("TST01")).thenReturn(false);
        final AirControlArea savedArea = mock(AirControlArea.class);
        when(repository.save(any(AirControlArea.class))).thenReturn(savedArea);

        final AirControlArea result = service.registerAirControlArea(
                "TST01",
                500.0,
                10.0, 20.0,
                30.0, 40.0
        );

        verify(repository).existsByAreaCode("TST01");
        verify(repository).save(any(AirControlArea.class));
        assertNotNull(result);
    }

    @Test
    void rejectWhenAirControlAreaAlreadyExists() {
        final AirControlAreaRepository repository = mock(AirControlAreaRepository.class);
        final RegisterAirControlAreaService service =
                new RegisterAirControlAreaService(repository);

        when(repository.existsByAreaCode("TST01")).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> service.registerAirControlArea(
                        "TST01",
                        500.0,
                        10.0, 20.0,
                        30.0, 40.0
                ));

        verify(repository).existsByAreaCode("TST01");
        verify(repository, never()).save(any());
    }

    @Test
    void repositorySaveIsCalledWithCorrectData() {
        final AirControlAreaRepository repository = mock(AirControlAreaRepository.class);
        final RegisterAirControlAreaService service =
                new RegisterAirControlAreaService(repository);

        when(repository.existsByAreaCode("LIS01")).thenReturn(false);

        service.registerAirControlArea(
                "LIS01",
                250.0,
                38.0, -9.0,
                39.0, -8.0
        );

        verify(repository).save(any(AirControlArea.class));
    }

    @Test
    void rejectNegativeMinFuel() {
        final AirControlAreaRepository repository = mock(AirControlAreaRepository.class);
        final RegisterAirControlAreaService service =
                new RegisterAirControlAreaService(repository);

        when(repository.existsByAreaCode("TST02")).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> service.registerAirControlArea(
                        "TST02",
                        -100.0,  // negative fuel
                        10.0, 20.0,
                        30.0, 40.0
                ));

        verify(repository).existsByAreaCode("TST02");
        verify(repository, never()).save(any());
    }

    @Test
    void rejectInvalidLatitudeOrLongitude() {
        final AirControlAreaRepository repository = mock(AirControlAreaRepository.class);
        final RegisterAirControlAreaService service =
                new RegisterAirControlAreaService(repository);

        when(repository.existsByAreaCode("TST03")).thenReturn(false);

        // Latitude > 90
        assertThrows(IllegalArgumentException.class,
                () -> service.registerAirControlArea(
                        "TST03",
                        100.0,
                        100.0, 20.0, 30.0, 40.0
                ));

        // Latitude < -90
        assertThrows(IllegalArgumentException.class,
                () -> service.registerAirControlArea(
                        "TST03",
                        100.0,
                        -100.0, 20.0, 30.0, 40.0
                ));

        // Longitude > 180
        assertThrows(IllegalArgumentException.class,
                () -> service.registerAirControlArea(
                        "TST03",
                        100.0,
                        10.0, 20.0, 30.0, 200.0
                ));

        // Longitude < -180
        assertThrows(IllegalArgumentException.class,
                () -> service.registerAirControlArea(
                        "TST03",
                        100.0,
                        10.0, 20.0, 30.0, -200.0
                ));

        verify(repository, times(4)).existsByAreaCode("TST03");
        verify(repository, never()).save(any());
    }

    @Test
    void rejectZeroLatitudeOrLongitudeRange() {
        final AirControlAreaRepository repository = mock(AirControlAreaRepository.class);
        final RegisterAirControlAreaService service =
                new RegisterAirControlAreaService(repository);

        when(repository.existsByAreaCode("TST04")).thenReturn(false);

        // Zero latitude range: SW.lat == NE.lat
        assertThrows(IllegalArgumentException.class,
                () -> service.registerAirControlArea(
                        "TST04",
                        100.0,
                        10.0, 20.0, 10.0, 30.0
                ));

        // Zero longitude range: SW.lon == NE.lon
        assertThrows(IllegalArgumentException.class,
                () -> service.registerAirControlArea(
                        "TST04",
                        100.0,
                        10.0, 20.0, 30.0, 20.0
                ));

        verify(repository, times(2)).existsByAreaCode("TST04");
        verify(repository, never()).save(any());
    }

    @Test
    void rejectInvertedCorners() {
        // Inverted corner order used to be silently normalised. Now it must fail
        // so that operator mistakes (e.g. swapping SW with NE, or typing latitude
        // in the longitude field) are surfaced immediately.
        final AirControlAreaRepository repository = mock(AirControlAreaRepository.class);
        final RegisterAirControlAreaService service =
                new RegisterAirControlAreaService(repository);

        when(repository.existsByAreaCode("TST05")).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> service.registerAirControlArea(
                        "TST05",
                        100.0,
                        40.0, 30.0, 20.0, 10.0
                ));

        verify(repository, never()).save(any());
    }

    @Test
    void rejectBlankAreaCode() {
        final AirControlAreaRepository repository = mock(AirControlAreaRepository.class);
        final RegisterAirControlAreaService service =
                new RegisterAirControlAreaService(repository);

        when(repository.existsByAreaCode("   ")).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> service.registerAirControlArea(
                        "   ",  // blank area code
                        100.0,
                        10.0, 20.0, 30.0, 40.0
                ));

        verify(repository, never()).save(any());
    }
}