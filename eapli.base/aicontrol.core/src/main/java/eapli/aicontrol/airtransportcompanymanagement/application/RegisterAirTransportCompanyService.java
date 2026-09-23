package eapli.aicontrol.airtransportcompanymanagement.application;

import eapli.aicontrol.airtransportcompanymanagement.domain.AirTransportCompany;
import eapli.aicontrol.airtransportcompanymanagement.repositories.AirTransportCompanyRepository;

public class RegisterAirTransportCompanyService {
    private final AirTransportCompanyRepository repository;

    public RegisterAirTransportCompanyService(final AirTransportCompanyRepository repository) {
        this.repository = repository;
    }

    public AirTransportCompany registerAirTransportCompany(final String companyName, final String countryIsoCode) {
        final String normalizedName = normalizeRequired(companyName, "companyName");
        if (repository.existsByCompanyName(normalizedName)) {
            throw new IllegalArgumentException("Company name already exists");
        }
        final AirTransportCompany company = new AirTransportCompany(normalizedName, countryIsoCode);
        return repository.save(company);
    }

    private static String normalizeRequired(final String value, final String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }
}