package eapli.aicontrol.collaboratormanagement.application;

import eapli.aicontrol.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aicontrol.aircontrolareamanagement.application.AirControlAreaRepositoryProvider;
import eapli.aicontrol.airtransportcompanymanagement.repositories.AirTransportCompanyRepository;
import eapli.aicontrol.airtransportcompanymanagement.application.AirTransportCompanyRepositoryProvider;
import eapli.aicontrol.collaboratormanagement.domain.CustomerType;

/**
 * Default implementation with safe dependency fallback.
 */
public class DefaultCustomerValidationService implements CustomerValidationService {

    private final AirTransportCompanyRepository companyRepository;
    private final AirControlAreaRepository areaRepository;


    public DefaultCustomerValidationService() {
        this(
                AirTransportCompanyRepositoryProvider.get(),
                AirControlAreaRepositoryProvider.get()
        );
    }


    public DefaultCustomerValidationService(
            final AirTransportCompanyRepository companyRepository,
            final AirControlAreaRepository areaRepository) {

        this.companyRepository = companyRepository;
        this.areaRepository = areaRepository;
    }

    @Override
    public void ensureCustomerExists(
            final CustomerType customerType,
            final String customerRef) {

        if (customerRef == null || customerRef.trim().isEmpty()) {
            throw new IllegalArgumentException("customerRef must not be blank");
        }

        final String normalizedRef = customerRef.trim();

        switch (customerType) {

            case AIR_TRANSPORT_COMPANY:

                if (!companyRepository.existsByCompanyName(normalizedRef)) {
                    throw new IllegalArgumentException("Unknown air transport company");
                }
                break;

            case AIR_CONTROL_AREA:

                if (!areaRepository.existsByAreaCode(normalizedRef)) {
                    throw new IllegalArgumentException("Unknown air control area");
                }
                break;

            default:
                throw new IllegalArgumentException("Unsupported customer type");
        }
    }
}