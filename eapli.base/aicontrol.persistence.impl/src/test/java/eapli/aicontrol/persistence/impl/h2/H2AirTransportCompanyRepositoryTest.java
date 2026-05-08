package eapli.aicontrol.persistence.impl.h2;

import eapli.aicontrol.airtransportcompanymanagement.domain.AirTransportCompany;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class H2AirTransportCompanyRepositoryTest {
    private static final String JDBC_URL = "jdbc:h2:~/eapliaicontrol";
    private static final String JDBC_USER = "sa";
    private static final String JDBC_PASSWORD = "";

    private final H2AirTransportCompanyRepository repository = new H2AirTransportCompanyRepository();

    @BeforeEach
    void cleanupTable() throws Exception {
        try (Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
             Statement stmt = conn.createStatement()) {
            stmt.execute("delete from AIR_TRANSPORT_COMPANY");
        }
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

    @Test
    void duplicateCompanyNameThrows() {
        final AirTransportCompany company = new AirTransportCompany("SkyLines", "PT");
        repository.save(company);

        assertThrows(IllegalStateException.class,
                () -> repository.save(new AirTransportCompany("SkyLines", "DE")));
    }
}