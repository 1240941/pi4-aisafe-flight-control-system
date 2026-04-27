package eapli.aicontrol.enginemodelmanagement.application;

import eapli.aicontrol.enginemodelmanagement.domain.EngineModel;
import eapli.aicontrol.enginemodelmanagement.domain.EngineType;
import eapli.aicontrol.enginemodelmanagement.repositories.EngineModelRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RegisterEngineModelServiceTest {

    @Test
    void registerSavesWhenUnique() {
        final EngineModelRepository repo = mock(EngineModelRepository.class);
        final RegisterEngineModelService service = new RegisterEngineModelService(repo);
        final EngineModel expected = new EngineModel("CFM56-7B", "CFM International", EngineType.TURBOFAN,
                121.4, "Jet A-1", 0.86);

        when(repo.existsByNameAndManufacturer("CFM56-7B", "CFM International")).thenReturn(false);
        when(repo.save(any(EngineModel.class))).thenReturn(expected);

        final EngineModel result = service.registerEngineModel(
                "CFM56-7B", "CFM International", EngineType.TURBOFAN, 121.4, "Jet A-1", 0.86);

        assertSame(expected, result);
        verify(repo).save(any(EngineModel.class));
    }

    @Test
    void registerRejectsDuplicate() {
        final EngineModelRepository repo = mock(EngineModelRepository.class);
        final RegisterEngineModelService service = new RegisterEngineModelService(repo);

        when(repo.existsByNameAndManufacturer("CFM56-7B", "CFM International")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> service.registerEngineModel(
                "CFM56-7B", "CFM International", EngineType.TURBOFAN, 121.4, "Jet A-1", 0.86));
        verify(repo, never()).save(any());
    }
}
