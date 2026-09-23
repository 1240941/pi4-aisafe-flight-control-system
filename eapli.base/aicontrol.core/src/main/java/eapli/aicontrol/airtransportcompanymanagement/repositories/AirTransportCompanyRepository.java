package eapli.aicontrol.airtransportcompanymanagement.repositories;

import eapli.aicontrol.airtransportcompanymanagement.domain.AirTransportCompany;

import java.util.Optional;

public interface AirTransportCompanyRepository {
    boolean existsByCompanyName(String companyName);

    AirTransportCompany save(AirTransportCompany company);

    Optional<AirTransportCompany> findByCompanyName(String companyName);

    Iterable<AirTransportCompany> findAll();
}