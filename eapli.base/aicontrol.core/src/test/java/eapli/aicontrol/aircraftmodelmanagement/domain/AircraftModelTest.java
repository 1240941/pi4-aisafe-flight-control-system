package eapli.aicontrol.aircraftmodelmanagement.domain;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AircraftModelTest {

    private static AircraftModel emptyEngines(final String modelName, final String manufacturer) {
        return new AircraftModel(modelName, manufacturer, AircraftType.PASSENGER,
                180, 10_000, 5_000, 20_000, 80_000, 70_000,
                0.35, 0.02, 120, 12_000, 800,
                List.of());
    }

    @Test
    void legacyConstructorAcceptsModelNameAndTypeOnly() {
        final AircraftModel model = new AircraftModel(" A320 ", AircraftType.PASSENGER);
        assertEquals("A320", model.modelName());
        assertEquals(AircraftModel.LEGACY_UNSPECIFIED_MANUFACTURER, model.manufacturerName());
        assertEquals(AircraftType.PASSENGER, model.type());
    }

    @Test
    void constructorRejectsInvalidArguments() {
        assertThrows(IllegalArgumentException.class,
                () -> new AircraftModel(" ", "Airbus", AircraftType.PASSENGER, 180, 1, 1, 1, 2, 2, 0.1, 0.01, 1, 1, 1,
                        List.of(new CertifiedEngineReference("E", "M"))));
        assertThrows(IllegalArgumentException.class,
                () -> new AircraftModel("A320", "Airbus", null, 180, 1, 1, 1, 2, 2, 0.1, 0.01, 1, 1, 1,
                        List.of(new CertifiedEngineReference("E", "M"))));
    }

    @Test
    void addCertifiedEngineRejectsBlankAndDuplicate() {
        final AircraftModel model = emptyEngines("A320", "Airbus");

        assertThrows(IllegalArgumentException.class, () -> model.addCertifiedEngine(" ", "CFM"));
        model.addCertifiedEngine("CFM56-5B", "CFM International");
        assertThrows(IllegalArgumentException.class,
                () -> model.addCertifiedEngine("CFM56-5B", "CFM International"));
    }

    @Test
    void storesTrimmedIdentityAndType() {
        final AircraftModel model = emptyEngines(" A320 ", " Airbus ");

        assertEquals("A320", model.modelName());
        assertEquals("Airbus", model.manufacturerName());
        assertEquals(AircraftType.PASSENGER, model.type());
    }

    @Test
    void constructorRejectsDuplicateCertifiedEnginesInList() {
        final CertifiedEngineReference dup = new CertifiedEngineReference("CFM56-5B", "CFM International");
        assertThrows(IllegalArgumentException.class,
                () -> new AircraftModel("A320", "Airbus", AircraftType.PASSENGER,
                        180, 10_000, 5_000, 20_000, 80_000, 70_000,
                        0.35, 0.02, 120, 12_000, 800,
                        List.of(dup, dup)));
    }

    @Test
    void restoreAndIdExposeAggregateIdentity() {
        final AircraftModelId id = new AircraftModelId("A321", "Airbus");
        final CertifiedEngineReference eng = new CertifiedEngineReference("PW1100G", "Pratt & Whitney");
        final AircraftModel model = AircraftModel.restore(id, AircraftType.PASSENGER,
                200, 20_000, 6_000, 48_000, 97_000, 78_000,
                0.4, 0.03, 130, 12_000, 900,
                List.of(eng));
        assertEquals(id, model.id());
        assertEquals(200, model.maxPassengerSeats());
        assertEquals(20_000, model.maxFuelCapacity());
        assertEquals(6_000, model.maxRange());
        assertEquals(48_000, model.operatingEmptyWeight());
        assertEquals(97_000, model.maxTakeoffWeight());
        assertEquals(78_000, model.maxLandingWeight());
        assertEquals(0.4, model.liftCoefficient());
        assertEquals(0.03, model.dragCoefficient());
        assertEquals(130, model.wingArea());
        assertEquals(12_000, model.serviceCeiling());
        assertEquals(900, model.cruiseSpeed());
        final Set<CertifiedEngineReference> engines = model.certifiedEngines();
        assertEquals(1, engines.size());
        assertTrue(engines.contains(eng));
    }

    @Test
    void restoreRejectsNullId() {
        assertThrows(IllegalArgumentException.class,
                () -> AircraftModel.restore(null, AircraftType.PASSENGER,
                        180, 10_000, 5_000, 20_000, 80_000, 70_000,
                        0.35, 0.02, 120, 12_000, 800,
                        List.of()));
    }

    @Test
    void constructorRejectsOperatingEmptyWeightAboveMaxTakeoff() {
        assertThrows(IllegalArgumentException.class,
                () -> new AircraftModel("X", "Y", AircraftType.CARGO,
                        10, 1, 1, 100_000, 50_000, 40_000,
                        0.1, 0.01, 1, 1, 1,
                        List.of(new CertifiedEngineReference("E", "M"))));
    }

    @Test
    void constructorRejectsMaxLandingAboveMaxTakeoff() {
        assertThrows(IllegalArgumentException.class,
                () -> new AircraftModel("X", "Y", AircraftType.CARGO,
                        10, 1, 1, 10_000, 50_000, 60_000,
                        0.1, 0.01, 1, 1, 1,
                        List.of(new CertifiedEngineReference("E", "M"))));
    }

    @Test
    void constructorRejectsNonPositiveNumericFields() {
        final List<CertifiedEngineReference> one = List.of(new CertifiedEngineReference("E", "M"));
        assertThrows(IllegalArgumentException.class,
                () -> new AircraftModel("X", "Y", AircraftType.CARGO,
                        0, 1, 1, 1, 2, 2, 0.1, 0.01, 1, 1, 1, one));
        assertThrows(IllegalArgumentException.class,
                () -> new AircraftModel("X", "Y", AircraftType.CARGO,
                        10, 0, 1, 1, 2, 2, 0.1, 0.01, 1, 1, 1, one));
        assertThrows(IllegalArgumentException.class,
                () -> new AircraftModel("X", "Y", AircraftType.CARGO,
                        10, 1, 1, 1, 2, 2, 0, 0.01, 1, 1, 1, one));
    }

    @Test
    void legacySingleArgAddCertifiedEngineUsesPlaceholderManufacturer() {
        final AircraftModel model = emptyEngines("A319", "Airbus");
        model.addCertifiedEngine("CFM56-5B");
        assertEquals(1, model.certifiedEngines().size());
        assertTrue(model.certifiedEngines().stream()
                .anyMatch(r -> r.engineModelName().equals("CFM56-5B")
                        && r.engineManufacturerName().equals(AircraftModel.LEGACY_UNSPECIFIED_MANUFACTURER)));
    }

    @Test
    void validateDoesNotThrow() {
        final AircraftModel model = emptyEngines("A318", "Airbus");
        model.validate();
    }

    @Test
    void protectedConstructorForOrm() throws Exception {
        final var ctor = AircraftModel.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        ctor.newInstance();
    }
}
