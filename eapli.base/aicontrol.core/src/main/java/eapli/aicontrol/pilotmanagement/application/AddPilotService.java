package eapli.aicontrol.pilotmanagement.application;

import eapli.aicontrol.aircraftmodelmanagement.repositories.AircraftModelRepository;
import eapli.aicontrol.pilotmanagement.domain.CertifiedAircraftModelNames;
import eapli.aicontrol.pilotmanagement.domain.Pilot;
import eapli.aicontrol.pilotmanagement.domain.PilotStatus;
import eapli.aicontrol.pilotmanagement.repositories.PilotRepository;
import eapli.aicontrol.usermanagement.domain.UserStatus;

import java.util.Objects;

public class    AddPilotService {

    private final PilotRepository repository;
    private final AircraftModelRepository aircraftModelRepository;

    public AddPilotService(final PilotRepository repository,
                           final AircraftModelRepository aircraftModelRepository) {
        this.repository = Objects.requireNonNull(repository);
        this.aircraftModelRepository = Objects.requireNonNull(aircraftModelRepository);
    }

    public Pilot addPilot(final eapli.aicontrol.usermanagement.domain.UserEmail email,
                          final String name,
                          final eapli.aicontrol.usermanagement.domain.PhoneNumber phone,
                          final eapli.aicontrol.usermanagement.domain.SecurityClearance security,
                          final eapli.aicontrol.usermanagement.domain.SkillsAssessment skills,
                          final String companyName,
                          final String position,
                          final CertifiedAircraftModelNames certifiedAircraftModels) {


        Objects.requireNonNull(email, "email must not be null");
        Objects.requireNonNull(name, "name must not be null");
        Objects.requireNonNull(phone, "phone must not be null");
        Objects.requireNonNull(security, "security must not be null");
        Objects.requireNonNull(skills, "skills must not be null");
        Objects.requireNonNull(companyName, "companyName must not be null");
        Objects.requireNonNull(position, "position must not be null");
        Objects.requireNonNull(certifiedAircraftModels, "certifiedAircraftModels must not be null");


        if (name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be blank");
        }
        if (companyName.isBlank()) {
            throw new IllegalArgumentException("Company name cannot be blank");
        }
        if (position.isBlank()) {
            throw new IllegalArgumentException("Position cannot be blank");
        }


        if (repository.existsByEmail(email)) {
            throw new IllegalArgumentException("Pilot email already exists");
        }

        for (final String modelName : certifiedAircraftModels.modelNames()) {
            if (aircraftModelRepository.ofIdentity(modelName).isEmpty()) {
                throw new IllegalArgumentException("aircraft model not registered: " + modelName);
            }
        }

        final Pilot pilot = new Pilot(
                email,
                name,
                phone,
                security,
                skills,
                UserStatus.ACTIVE,
                companyName.trim(),
                position.trim(),
                certifiedAircraftModels,
                PilotStatus.ACTIVE
        );


        return repository.save(pilot);
    }
}