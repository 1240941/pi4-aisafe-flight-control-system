package eapli.aicontrol.persistence.impl.inmemory;

import eapli.aicontrol.airtransportcompanymanagement.domain.AirTransportCompany;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryAirTransportCompanyRepositoryTest {

    private InMemoryAirTransportCompanyRepository repository;

    @BeforeEach
    void setup() {
        repository = new InMemoryAirTransportCompanyRepository();
    }

    @Test
    void saveExistsFindByAndFindAllWork() {
        final AirTransportCompany company = new AirTransportCompany("SkyLines", "PT");

        assertFalse(repository.existsByCompanyName("SkyLines"));
        final AirTransportCompany saved = repository.save(company);

        assertSame(company, saved);
        assertTrue(repository.existsByCompanyName("skylines"));
        assertTrue(repository.findByCompanyName("SKYLINES").isPresent());
        assertEquals("PT", repository.findByCompanyName("SkyLines").orElseThrow().countryIsoCode());
        assertTrue(StreamSupport.stream(repository.findAll().spliterator(), false)
                .anyMatch(c -> c.companyName().equals("SkyLines") && c.countryIsoCode().equals("PT")));
    }
}
