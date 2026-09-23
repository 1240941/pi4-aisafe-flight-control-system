package eapli.aicontrol.aircraftmodelmanagement.application;

import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftModel;
import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftType;
import eapli.aicontrol.aircraftmodelmanagement.domain.CertifiedEngineReference;
import eapli.aicontrol.aircraftmodelmanagement.repositories.AircraftModelRepository;
import eapli.aicontrol.enginemodelmanagement.domain.EngineModel;
import eapli.aicontrol.enginemodelmanagement.domain.EngineType;
import eapli.aicontrol.enginemodelmanagement.repositories.EngineModelRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RegisterAircraftModelServiceTest {

    private static final List<CertifiedEngineReference> ONE_ENGINE = List.of(
            new CertifiedEngineReference("CFM56-7B", "CFM International"));

    @Test
    void registerSavesWhenUniqueAndEnginesShareType() {
        final AircraftModelRepository aircraftRepo = mock(AircraftModelRepository.class);
        final EngineModelRepository engineRepo = mock(EngineModelRepository.class);
        final RegisterAircraftModelService service = new RegisterAircraftModelService(aircraftRepo, engineRepo);

        final EngineModel engine = new EngineModel("CFM56-7B", "CFM International", EngineType.TURBOFAN,
                121.4, "Jet A-1", 0.86);
        final AircraftModel saved = new AircraftModel("737-800", "Boeing", AircraftType.PASSENGER,
                189, 26_020, 5_765, 41_413, 79_015, 66_361,
                0.78, 0.03, 124.6, 12_500, 850,
                ONE_ENGINE);

        when(aircraftRepo.findByNameAndManufacturer("737-800", "Boeing")).thenReturn(Optional.empty());
        when(engineRepo.findByNameAndManufacturer("CFM56-7B", "CFM International")).thenReturn(Optional.of(engine));
        when(aircraftRepo.save(any(AircraftModel.class))).thenReturn(saved);

        final AircraftModel result = service.registerAircraftModel("737-800", "Boeing", AircraftType.PASSENGER,
                189, 26_020, 5_765, 41_413, 79_015, 66_361,
                0.78, 0.03, 124.6, 12_500, 850,
                ONE_ENGINE);

        assertSame(saved, result);
        verify(aircraftRepo).save(any(AircraftModel.class));
    }

    @Test
    void registerRejectsDuplicateAircraftKey() {
        final AircraftModelRepository aircraftRepo = mock(AircraftModelRepository.class);
        final EngineModelRepository engineRepo = mock(EngineModelRepository.class);
        final RegisterAircraftModelService service = new RegisterAircraftModelService(aircraftRepo, engineRepo);

        when(aircraftRepo.findByNameAndManufacturer("737-800", "Boeing"))
                .thenReturn(Optional.of(mock(AircraftModel.class)));

        assertThrows(IllegalArgumentException.class, () -> service.registerAircraftModel(
                "737-800", "Boeing", AircraftType.PASSENGER,
                189, 26_020, 5_765, 41_413, 79_015, 66_361,
                0.78, 0.03, 124.6, 12_500, 850,
                ONE_ENGINE));
        verify(aircraftRepo, never()).save(any());
    }

    @Test
    void registerRejectsWhenNoCertifiedEnginesProvided() {
        final AircraftModelRepository aircraftRepo = mock(AircraftModelRepository.class);
        final EngineModelRepository engineRepo = mock(EngineModelRepository.class);
        final RegisterAircraftModelService service = new RegisterAircraftModelService(aircraftRepo, engineRepo);

        assertThrows(IllegalArgumentException.class, () -> service.registerAircraftModel(
                "737-800", "Boeing", AircraftType.PASSENGER,
                189, 26_020, 5_765, 41_413, 79_015, 66_361,
                0.78, 0.03, 124.6, 12_500, 850,
                List.of()));
    }

    @Test
    void registerRejectsMixedEngineTypes() {
        final AircraftModelRepository aircraftRepo = mock(AircraftModelRepository.class);
        final EngineModelRepository engineRepo = mock(EngineModelRepository.class);
        final RegisterAircraftModelService service = new RegisterAircraftModelService(aircraftRepo, engineRepo);

        final EngineModel turbofan = new EngineModel("CFM56-7B", "CFM International", EngineType.TURBOFAN,
                121.4, "Jet A-1", 0.86);
        final EngineModel turboprop = new EngineModel("PT6A-34", "Pratt & Whitney", EngineType.TURBOPROP,
                560.0, "Jet A", 0.78);

        when(aircraftRepo.findByNameAndManufacturer("X", "Y")).thenReturn(Optional.empty());
        when(engineRepo.findByNameAndManufacturer("CFM56-7B", "CFM International")).thenReturn(Optional.of(turbofan));
        when(engineRepo.findByNameAndManufacturer("PT6A-34", "Pratt & Whitney")).thenReturn(Optional.of(turboprop));

        final List<CertifiedEngineReference> two = List.of(
                new CertifiedEngineReference("CFM56-7B", "CFM International"),
                new CertifiedEngineReference("PT6A-34", "Pratt & Whitney"));

        assertThrows(IllegalArgumentException.class, () -> service.registerAircraftModel(
                "X", "Y", AircraftType.CARGO,
                10, 1, 1, 1, 2, 2, 0.1, 0.01, 1, 1, 1,
                two));
        verify(aircraftRepo, never()).save(any());
    }

    @Test
    void registerRejectsWhenReferencedEngineNotFound() {
        final AircraftModelRepository aircraftRepo = mock(AircraftModelRepository.class);
        final EngineModelRepository engineRepo = mock(EngineModelRepository.class);
        final RegisterAircraftModelService service = new RegisterAircraftModelService(aircraftRepo, engineRepo);

        when(aircraftRepo.findByNameAndManufacturer("737-800", "Boeing")).thenReturn(Optional.empty());
        when(engineRepo.findByNameAndManufacturer("CFM56-7B", "CFM International")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> service.registerAircraftModel(
                "737-800", "Boeing", AircraftType.PASSENGER,
                189, 26_020, 5_765, 41_413, 79_015, 66_361,
                0.78, 0.03, 124.6, 12_500, 850,
                ONE_ENGINE));
        verify(aircraftRepo, never()).save(any());
    }

    @Test
    void registerRejectsNullCertifiedEnginesList() {
        final AircraftModelRepository aircraftRepo = mock(AircraftModelRepository.class);
        final EngineModelRepository engineRepo = mock(EngineModelRepository.class);
        final RegisterAircraftModelService service = new RegisterAircraftModelService(aircraftRepo, engineRepo);

        assertThrows(IllegalArgumentException.class, () -> service.registerAircraftModel(
                "737-800", "Boeing", AircraftType.PASSENGER,
                189, 26_020, 5_765, 41_413, 79_015, 66_361,
                0.78, 0.03, 124.6, 12_500, 850,
                null));
    }

    @Test
    void constructorRejectsNullRepositories() {
        final EngineModelRepository engineRepo = mock(EngineModelRepository.class);
        assertThrows(NullPointerException.class, () -> new RegisterAircraftModelService(null, engineRepo));
        final AircraftModelRepository aircraftRepo = mock(AircraftModelRepository.class);
        assertThrows(NullPointerException.class, () -> new RegisterAircraftModelService(aircraftRepo, null));
    }
}
