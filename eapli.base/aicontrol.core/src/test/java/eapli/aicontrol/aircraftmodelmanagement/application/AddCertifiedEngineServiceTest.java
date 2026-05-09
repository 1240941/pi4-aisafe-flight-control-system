package eapli.aicontrol.aircraftmodelmanagement.application;

import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftModel;
import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftType;
import eapli.aicontrol.aircraftmodelmanagement.domain.CertifiedEngineReference;
import eapli.aicontrol.aircraftmodelmanagement.domain.EngineCompatibilityPolicy;
import eapli.aicontrol.aircraftmodelmanagement.repositories.AircraftModelRepository;
import eapli.aicontrol.enginemodelmanagement.domain.EngineModel;
import eapli.aicontrol.enginemodelmanagement.domain.EngineType;
import eapli.aicontrol.enginemodelmanagement.repositories.EngineModelRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AddCertifiedEngineServiceTest {

    private static AircraftModel emptyAircraft() {
        return new AircraftModel("A320-200", "Airbus", AircraftType.PASSENGER,
                180, 10_000, 5_000, 20_000, 80_000, 70_000,
                0.35, 0.02, 120, 12_000, 800,
                List.of());
    }

    @Test
    void legacyTwoArgApiResolvesAircraftByNameAndEngineByFindAll() {
        final AircraftModelRepository aircraftRepo = mock(AircraftModelRepository.class);
        final EngineModelRepository engineRepo = mock(EngineModelRepository.class);
        final AddCertifiedEngineService service =
                new AddCertifiedEngineService(aircraftRepo, engineRepo, new EngineCompatibilityPolicy());

        final AircraftModel aircraftModel = new AircraftModel("A320-200", "Airbus", AircraftType.PASSENGER,
                180, 10_000, 5_000, 20_000, 80_000, 70_000,
                0.35, 0.02, 120, 12_000, 800,
                List.of());
        final EngineModel compatibleEngine = new EngineModel("CFM56-5B", "CFM International", EngineType.TURBOFAN,
                120.0, "Jet A-1", 0.85);

        when(aircraftRepo.ofIdentity("A320-200")).thenReturn(Optional.of(aircraftModel));
        when(engineRepo.findAll()).thenReturn(List.of(compatibleEngine));

        service.addCertifiedEngine("A320-200", "CFM56-5B");

        verify(aircraftRepo).save(aircraftModel);
    }

    @Test
    void addCompatibleEngineToAircraftModel() {
        final AircraftModelRepository aircraftRepo = mock(AircraftModelRepository.class);
        final EngineModelRepository engineRepo = mock(EngineModelRepository.class);
        final AddCertifiedEngineService service =
                new AddCertifiedEngineService(aircraftRepo, engineRepo, new EngineCompatibilityPolicy());

        final AircraftModel aircraftModel = emptyAircraft();
        final EngineModel compatibleEngine = new EngineModel("CFM56-5B", "CFM International", EngineType.TURBOFAN,
                120.0, "Jet A-1", 0.85);

        when(aircraftRepo.findByNameAndManufacturer("A320-200", "Airbus")).thenReturn(Optional.of(aircraftModel));
        when(engineRepo.findByNameAndManufacturer("CFM56-5B", "CFM International"))
                .thenReturn(Optional.of(compatibleEngine));

        service.addCertifiedEngine("A320-200", "Airbus", "CFM56-5B", "CFM International");

        verify(aircraftRepo).save(aircraftModel);
    }

    @Test
    void rejectIncompatibleEngineType() {
        final AircraftModelRepository aircraftRepo = mock(AircraftModelRepository.class);
        final EngineModelRepository engineRepo = mock(EngineModelRepository.class);
        final AddCertifiedEngineService service =
                new AddCertifiedEngineService(aircraftRepo, engineRepo, new EngineCompatibilityPolicy());

        final AircraftModel aircraftModel = emptyAircraft();
        final EngineModel incompatibleEngine = new EngineModel("PT6A-34", "Pratt & Whitney", EngineType.TURBOPROP,
                560.0, "Jet A", 0.78);

        when(aircraftRepo.findByNameAndManufacturer("A320-200", "Airbus")).thenReturn(Optional.of(aircraftModel));
        when(engineRepo.findByNameAndManufacturer("PT6A-34", "Pratt & Whitney"))
                .thenReturn(Optional.of(incompatibleEngine));

        assertThrows(IllegalArgumentException.class,
                () -> service.addCertifiedEngine("A320-200", "Airbus", "PT6A-34", "Pratt & Whitney"));
    }

    @Test
    void rejectDuplicateCertifiedEngineInSameAircraftModel() {
        final AircraftModelRepository aircraftRepo = mock(AircraftModelRepository.class);
        final EngineModelRepository engineRepo = mock(EngineModelRepository.class);
        final AddCertifiedEngineService service =
                new AddCertifiedEngineService(aircraftRepo, engineRepo, new EngineCompatibilityPolicy());

        final AircraftModel aircraftModel = new AircraftModel("A320-200", "Airbus", AircraftType.PASSENGER,
                180, 10_000, 5_000, 20_000, 80_000, 70_000,
                0.35, 0.02, 120, 12_000, 800,
                List.of(new CertifiedEngineReference("CFM56-5B", "CFM International")));
        final EngineModel compatibleEngine = new EngineModel("CFM56-5B", "CFM International", EngineType.TURBOFAN,
                120.0, "Jet A-1", 0.85);

        when(aircraftRepo.findByNameAndManufacturer("A320-200", "Airbus")).thenReturn(Optional.of(aircraftModel));
        when(engineRepo.findByNameAndManufacturer("CFM56-5B", "CFM International"))
                .thenReturn(Optional.of(compatibleEngine));

        assertThrows(IllegalArgumentException.class,
                () -> service.addCertifiedEngine("A320-200", "Airbus", "CFM56-5B", "CFM International"));
    }

    @Test
    void rejectWhenAircraftModelDoesNotExist() {
        final AircraftModelRepository aircraftRepo = mock(AircraftModelRepository.class);
        final EngineModelRepository engineRepo = mock(EngineModelRepository.class);
        final AddCertifiedEngineService service =
                new AddCertifiedEngineService(aircraftRepo, engineRepo, new EngineCompatibilityPolicy());

        when(aircraftRepo.findByNameAndManufacturer("UNKNOWN", "Airbus")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> service.addCertifiedEngine("UNKNOWN", "Airbus", "CFM56-5B", "CFM International"));
    }

    @Test
    void legacyApiRejectsBlankEngineName() {
        final AircraftModelRepository aircraftRepo = mock(AircraftModelRepository.class);
        final EngineModelRepository engineRepo = mock(EngineModelRepository.class);
        final AddCertifiedEngineService service =
                new AddCertifiedEngineService(aircraftRepo, engineRepo, new EngineCompatibilityPolicy());

        when(aircraftRepo.ofIdentity("A320-200")).thenReturn(Optional.of(emptyAircraft()));

        assertThrows(IllegalArgumentException.class, () -> service.addCertifiedEngine("A320-200", " "));
    }

    @Test
    void rejectWhenEngineModelDoesNotExist() {
        final AircraftModelRepository aircraftRepo = mock(AircraftModelRepository.class);
        final EngineModelRepository engineRepo = mock(EngineModelRepository.class);
        final AddCertifiedEngineService service =
                new AddCertifiedEngineService(aircraftRepo, engineRepo, new EngineCompatibilityPolicy());

        final AircraftModel aircraftModel = emptyAircraft();
        when(aircraftRepo.findByNameAndManufacturer("A320-200", "Airbus")).thenReturn(Optional.of(aircraftModel));
        when(engineRepo.findByNameAndManufacturer("UNKNOWN-ENGINE", "X")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> service.addCertifiedEngine("A320-200", "Airbus", "UNKNOWN-ENGINE", "X"));
    }
}
