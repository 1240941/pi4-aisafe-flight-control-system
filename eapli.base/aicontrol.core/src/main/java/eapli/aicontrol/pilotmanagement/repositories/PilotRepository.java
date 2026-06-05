package eapli.aicontrol.pilotmanagement.repositories;

import eapli.aicontrol.pilotmanagement.domain.Pilot;
import eapli.aicontrol.usermanagement.domain.UserEmail;

import java.util.List;
import java.util.Optional;

public interface PilotRepository {

    Pilot save(Pilot pilot);

    List<Pilot> findByCompanyName(String companyName);

    boolean existsByEmail(UserEmail email);

    Optional<Pilot> findByEmail(UserEmail email);

    Pilot update(Pilot pilot);
}