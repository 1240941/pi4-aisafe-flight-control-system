package eapli.aicontrol.airtransportcompanymanagement.application;

import eapli.aicontrol.airtransportcompanymanagement.domain.AirTransportCompany;
import eapli.aicontrol.airtransportcompanymanagement.repositories.AirTransportCompanyRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RegisterAirTransportCompanyServiceTest {

    @Test
    void registerSavesWhenCompanyNameIsUnique() {
        final AirTransportCompanyRepository repository = mock(AirTransportCompanyRepository.class);
        final RegisterAirTransportCompanyService service = new RegisterAirTransportCompanyService(repository);
        final AirTransportCompany expected = new AirTransportCompany("SkyLines", "PT");

        when(repository.existsByCompanyName("SkyLines")).thenReturn(false);
        when(repository.save(any(AirTransportCompany.class))).thenReturn(expected);

        final AirTransportCompany result = service.registerAirTransportCompany("SkyLines", "PT");

        assertSame(expected, result);
        verify(repository).save(any(AirTransportCompany.class));
    }

    @Test
    void registerRejectsDuplicateCompanyName() {
        final AirTransportCompanyRepository repository = mock(AirTransportCompanyRepository.class);
        final RegisterAirTransportCompanyService service = new RegisterAirTransportCompanyService(repository);

        when(repository.existsByCompanyName("SkyLines")).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> service.registerAirTransportCompany("SkyLines", "PT"));
        verify(repository, never()).save(any());
    }

    @Test
    void registerNormalizesCompanyNameBeforeLookup() {
        final AirTransportCompanyRepository repository = mock(AirTransportCompanyRepository.class);
        final RegisterAirTransportCompanyService service = new RegisterAirTransportCompanyService(repository);

        when(repository.existsByCompanyName("SkyLines")).thenReturn(false);
        when(repository.save(any(AirTransportCompany.class))).thenAnswer(inv -> inv.getArgument(0));

        service.registerAirTransportCompany("  SkyLines  ", "PT");

        verify(repository).existsByCompanyName(eq("SkyLines"));
    }

    @Test
    void registerRejectsBlankNameBeforeRepositoryCalls() {
        final AirTransportCompanyRepository repository = mock(AirTransportCompanyRepository.class);
        final RegisterAirTransportCompanyService service = new RegisterAirTransportCompanyService(repository);

        assertThrows(IllegalArgumentException.class,
                () -> service.registerAirTransportCompany(" ", "PT"));

        verify(repository, never()).existsByCompanyName(any());
        verify(repository, never()).save(any());
    }

    @Test
    void registerRejectsInvalidCountry() {
        final AirTransportCompanyRepository repository = mock(AirTransportCompanyRepository.class);
        final RegisterAirTransportCompanyService service = new RegisterAirTransportCompanyService(repository);

        when(repository.existsByCompanyName("SkyLines")).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> service.registerAirTransportCompany("SkyLines", "PRT"));
        verify(repository, never()).save(any());
    }
}