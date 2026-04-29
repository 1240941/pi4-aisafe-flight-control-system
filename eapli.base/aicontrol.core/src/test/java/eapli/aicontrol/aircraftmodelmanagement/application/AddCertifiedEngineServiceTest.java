package eapli.aicontrol.aircraftmodelmanagement.application;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftModel;
import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftType;
import eapli.aicontrol.aircraftmodelmanagement.domain.EngineCompatibilityPolicy;
import eapli.aicontrol.aircraftmodelmanagement.repositories.AircraftModelRepository;
import eapli.aicontrol.enginemodelmanagement.domain.EngineModel;
import eapli.aicontrol.enginemodelmanagement.domain.EngineType;
import eapli.aicontrol.enginemodelmanagement.repositories.EngineModelRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

class AddCertifiedEngineServiceTest {

    @Test
    void addCompatibleEngineToAircraftModel() {
        final AircraftModelRepository aircraftRepo = mock(AircraftModelRepository.class);
        final EngineModelRepository engineRepo = mock(EngineModelRepository.class);
        final AddCertifiedEngineService service =
                new AddCertifiedEngineService(aircraftRepo, engineRepo, new EngineCompatibilityPolicy());

        final AircraftModel aircraftModel = new AircraftModel("A320-200", AircraftType.PASSENGER);
        final EngineModel compatibleEngine = new EngineModel("CFM56-5B", "CFM International", EngineType.TURBOFAN,
                120.0, "Jet A-1", 0.85);

        when(aircraftRepo.ofIdentity("A320-200")).thenReturn(Optional.of(aircraftModel));
        when(engineRepo.findAll()).thenReturn(List.of(compatibleEngine));

        service.addCertifiedEngine("A320-200", "CFM56-5B");

        verify(aircraftRepo).save(aircraftModel);
    }

    @Test
    void rejectIncompatibleEngineType() {
        final AircraftModelRepository aircraftRepo = mock(AircraftModelRepository.class);
        final EngineModelRepository engineRepo = mock(EngineModelRepository.class);
        final AddCertifiedEngineService service =
                new AddCertifiedEngineService(aircraftRepo, engineRepo, new EngineCompatibilityPolicy());

        final AircraftModel aircraftModel = new AircraftModel("A320-200", AircraftType.PASSENGER);
        final EngineModel incompatibleEngine = new EngineModel("PT6A-34", "Pratt & Whitney", EngineType.TURBOPROP,
                560.0, "Jet A", 0.78);

        when(aircraftRepo.ofIdentity("A320-200")).thenReturn(Optional.of(aircraftModel));
        when(engineRepo.findAll()).thenReturn(List.of(incompatibleEngine));

        assertThrows(IllegalArgumentException.class, () -> service.addCertifiedEngine("A320-200", "PT6A-34"));
    }

    @Test
    void rejectDuplicateCertifiedEngineInSameAircraftModel() {
        final AircraftModelRepository aircraftRepo = mock(AircraftModelRepository.class);
        final EngineModelRepository engineRepo = mock(EngineModelRepository.class);
        final AddCertifiedEngineService service =
                new AddCertifiedEngineService(aircraftRepo, engineRepo, new EngineCompatibilityPolicy());

        final AircraftModel aircraftModel = new AircraftModel("A320-200", AircraftType.PASSENGER);
        aircraftModel.addCertifiedEngine("CFM56-5B");
        final EngineModel compatibleEngine = new EngineModel("CFM56-5B", "CFM International", EngineType.TURBOFAN,
                120.0, "Jet A-1", 0.85);

        when(aircraftRepo.ofIdentity("A320-200")).thenReturn(Optional.of(aircraftModel));
        when(engineRepo.findAll()).thenReturn(List.of(compatibleEngine));

        assertThrows(IllegalArgumentException.class, () -> service.addCertifiedEngine("A320-200", "CFM56-5B"));
    }

    @Test
    void rejectWhenAircraftModelDoesNotExist() {
        final AircraftModelRepository aircraftRepo = mock(AircraftModelRepository.class);
        final EngineModelRepository engineRepo = mock(EngineModelRepository.class);
        final AddCertifiedEngineService service =
                new AddCertifiedEngineService(aircraftRepo, engineRepo, new EngineCompatibilityPolicy());

        when(aircraftRepo.ofIdentity("UNKNOWN")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> service.addCertifiedEngine("UNKNOWN", "CFM56-5B"));
    }

    @Test
    void rejectWhenEngineModelDoesNotExist() {
        final AircraftModelRepository aircraftRepo = mock(AircraftModelRepository.class);
        final EngineModelRepository engineRepo = mock(EngineModelRepository.class);
        final AddCertifiedEngineService service =
                new AddCertifiedEngineService(aircraftRepo, engineRepo, new EngineCompatibilityPolicy());

        final AircraftModel aircraftModel = new AircraftModel("A320-200", AircraftType.PASSENGER);
        when(aircraftRepo.ofIdentity("A320-200")).thenReturn(Optional.of(aircraftModel));
        when(engineRepo.findAll()).thenReturn(List.of());

        assertThrows(IllegalArgumentException.class, () -> service.addCertifiedEngine("A320-200", "UNKNOWN-ENGINE"));
    }
}
