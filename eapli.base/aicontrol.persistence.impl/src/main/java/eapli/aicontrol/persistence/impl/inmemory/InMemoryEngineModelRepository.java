package eapli.aicontrol.persistence.impl.inmemory;

import eapli.aicontrol.enginemodelmanagement.domain.EngineModel;
import eapli.aicontrol.enginemodelmanagement.repositories.EngineModelRepository;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public class InMemoryEngineModelRepository implements EngineModelRepository {

    private final Map<String, EngineModel> modelsByKey = new LinkedHashMap<>();

    @Override
    public Optional<EngineModel> findByNameAndManufacturer(final String name, final String manufacturerName) {
        if (name == null || name.isBlank() || manufacturerName == null || manufacturerName.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(modelsByKey.get(compositeKey(name, manufacturerName)));
    }

    @Override
    public boolean existsByNameAndManufacturer(final String name, final String manufacturerName) {
        return findByNameAndManufacturer(name, manufacturerName).isPresent();
    }

    @Override
    public EngineModel save(final EngineModel engineModel) {
        modelsByKey.put(compositeKey(engineModel.name(), engineModel.manufacturerName()), engineModel);
        return engineModel;
    }

    @Override
    public Iterable<EngineModel> findAll() {
        return modelsByKey.values().stream()
                .sorted((a, b) -> {
                    final int byManufacturer = a.manufacturerName().compareToIgnoreCase(b.manufacturerName());
                    if (byManufacturer != 0) {
                        return byManufacturer;
                    }
                    return a.name().compareToIgnoreCase(b.name());
                })
                .toList();
    }

    private static String compositeKey(final String name, final String manufacturerName) {
        return name.trim().toLowerCase(Locale.ROOT) + "|" + manufacturerName.trim().toLowerCase(Locale.ROOT);
    }
}
