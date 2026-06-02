package eapli.aicontrol.persistence.impl.jpa.mapper;

import eapli.aicontrol.airtransportcompanymanagement.domain.AirTransportCompany;
import eapli.aicontrol.persistence.impl.jpa.dto.AirTransportCompanyDTO;

public final class AirTransportCompanyMapper {

    private AirTransportCompanyMapper() {
    }

    public static AirTransportCompany toDomain(final AirTransportCompanyDTO dto) {
        if (dto == null) {
            return null;
        }
        return new AirTransportCompany(dto.companyName(), dto.countryIsoCode());
    }

    public static AirTransportCompanyDTO toDto(final AirTransportCompany company) {
        if (company == null) {
            return null;
        }
        return new AirTransportCompanyDTO(company.companyName(), company.countryIsoCode());
    }
}
