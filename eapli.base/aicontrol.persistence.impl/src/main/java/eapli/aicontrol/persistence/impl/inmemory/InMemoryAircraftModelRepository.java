package eapli.aicontrol.persistence.impl.inmemory;

import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftModel;
import eapli.aicontrol.aircraftmodelmanagement.repositories.AircraftModelRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public class InMemoryAircraftModelRepository implements AircraftModelRepository {

    private final Map<String, AircraftModel> modelsByKey = new LinkedHashMap<>();

    @Override
    public Optional<AircraftModel> ofIdentity(final String modelName) {
        if (modelName == null || modelName.isBlank()) {
            return Optional.empty();
        }
        final List<AircraftModel> matches = new ArrayList<>();
        final String normalizedName = modelName.trim().toLowerCase(Locale.ROOT);
        for (final AircraftModel model : modelsByKey.values()) {
            if (model.modelName().toLowerCase(Locale.ROOT).equals(normalizedName)) {
                matches.add(model);
            }
        }
        if (matches.isEmpty()) {
            return Optional.empty();
        }
        if (matches.size() > 1) {
            throw new IllegalStateException(
                    "Multiple aircraft models share the same name; use findByNameAndManufacturer");
        }
        return Optional.of(matches.getFirst());
    }

    @Override
    public Optional<AircraftModel> findByNameAndManufacturer(final String modelName, final String manufacturerName) {
        if (modelName == null || modelName.isBlank() || manufacturerName == null || manufacturerName.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(modelsByKey.get(compositeKey(modelName, manufacturerName)));
    }

    @Override
    public AircraftModel save(final AircraftModel aircraftModel) {
        modelsByKey.put(compositeKey(aircraftModel.modelName(), aircraftModel.manufacturerName()), aircraftModel);
        return aircraftModel;
    }

    private static String compositeKey(final String modelName, final String manufacturerName) {
        return modelName.trim().toLowerCase(Locale.ROOT) + "|" + manufacturerName.trim().toLowerCase(Locale.ROOT);
    }
}
