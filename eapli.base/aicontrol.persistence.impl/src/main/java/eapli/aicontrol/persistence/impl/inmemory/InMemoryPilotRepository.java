package eapli.aicontrol.persistence.impl.inmemory;

import eapli.aicontrol.pilotmanagement.domain.Pilot;
import eapli.aicontrol.pilotmanagement.repositories.PilotRepository;
import eapli.aicontrol.usermanagement.domain.UserEmail;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

public class InMemoryPilotRepository implements PilotRepository {

    private final Map<String, Pilot> pilotsByEmail = new LinkedHashMap<>();

    @Override
    public Pilot save(final Pilot pilot) {
        pilotsByEmail.put(normalizeEmail(pilot.email().address()), pilot);
        return pilot;
    }

    @Override
    public List<Pilot> findByCompanyName(final String companyName) {
        final String normalizedCompany = companyName == null ? "" : companyName.trim().toLowerCase(Locale.ROOT);
        final List<Pilot> result = new ArrayList<>();
        for (final Pilot pilot : pilotsByEmail.values()) {
            if (pilot.companyName().toLowerCase(Locale.ROOT).equals(normalizedCompany)) {
                result.add(pilot);
            }
        }
        result.sort(Comparator.comparing(p -> p.email().address(), String.CASE_INSENSITIVE_ORDER));
        return result;
    }

    @Override
    public boolean existsByEmail(final UserEmail email) {
        return pilotsByEmail.containsKey(normalizeEmail(email.address()));
    }

    @Override
    public Optional<Pilot> findByEmail(final UserEmail email) {
        return Optional.ofNullable(pilotsByEmail.get(normalizeEmail(email.address())));
    }

    @Override
    public Pilot update(final Pilot pilot) {
        return save(pilot);
    }

    void forEachPilot(final Consumer<Pilot> consumer) {
        pilotsByEmail.values().forEach(consumer);
    }

    private static String normalizeEmail(final String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
