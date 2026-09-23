package eapli.aicontrol.persistence.impl.inmemory;

import eapli.aicontrol.airtransportcompanymanagement.domain.AirTransportCompany;
import eapli.aicontrol.airtransportcompanymanagement.repositories.AirTransportCompanyRepository;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public class InMemoryAirTransportCompanyRepository implements AirTransportCompanyRepository {

    private final Map<String, AirTransportCompany> companiesByName = new LinkedHashMap<>();

    @Override
    public boolean existsByCompanyName(final String companyName) {
        return companiesByName.containsKey(normalizeCompanyName(companyName));
    }

    @Override
    public AirTransportCompany save(final AirTransportCompany company) {
        companiesByName.put(normalizeCompanyName(company.companyName()), company);
        return company;
    }

    @Override
    public Optional<AirTransportCompany> findByCompanyName(final String companyName) {
        if (companyName == null || companyName.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(companiesByName.get(normalizeCompanyName(companyName)));
    }

    @Override
    public Iterable<AirTransportCompany> findAll() {
        return companiesByName.values().stream().toList();
    }

    private static String normalizeCompanyName(final String companyName) {
        return companyName.trim().toUpperCase(Locale.ROOT);
    }
}
