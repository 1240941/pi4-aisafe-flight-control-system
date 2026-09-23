package eapli.aicontrol.pilotmanagement.domain;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CertifiedAircraftModelNamesTest {

    @Test
    void storesModelsCorrectly() {
        CertifiedAircraftModelNames models =
                new CertifiedAircraftModelNames(List.of("A320", "B737"));

        assertEquals(List.of("A320", "B737"), models.modelNames());
    }

    @Test
    void rejectsNullList() {
        assertThrows(IllegalArgumentException.class,
                () -> new CertifiedAircraftModelNames(null));
    }

    @Test
    void rejectsEmptyList() {
        assertThrows(IllegalArgumentException.class,
                () -> new CertifiedAircraftModelNames(List.of()));
    }

    @Test
    void rejectsBlankInsideList() {
        assertThrows(IllegalArgumentException.class,
                () -> new CertifiedAircraftModelNames(List.of("A320", " ")));
    }

    @Test
    void rejectsDuplicateModels() {
        assertThrows(IllegalArgumentException.class,
                () -> new CertifiedAircraftModelNames(List.of("A320", "A320")));
    }

    @Test
    void equalsWorksCorrectly() {
        CertifiedAircraftModelNames a =
                new CertifiedAircraftModelNames(List.of("A320", "B737"));

        CertifiedAircraftModelNames b =
                new CertifiedAircraftModelNames(List.of("A320", "B737"));

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void toStringContainsAllModels() {
        CertifiedAircraftModelNames models =
                new CertifiedAircraftModelNames(List.of("A320", "B737"));

        String str = models.toString();

        assertTrue(str.contains("A320"));
        assertTrue(str.contains("B737"));
    }

    @Test
    void immutabilityOfReturnedList() {
        CertifiedAircraftModelNames models =
                new CertifiedAircraftModelNames(List.of("A320"));

        assertThrows(UnsupportedOperationException.class,
                () -> models.modelNames().add("B737"));
    }

    @Test
    void trimsModelNamesBeforeStoring() {
        CertifiedAircraftModelNames models =
                new CertifiedAircraftModelNames(List.of("  A320  ", "  B737 "));

        assertEquals(List.of("A320", "B737"), models.modelNames());
    }

    @Test
    void rejectsDuplicateModelsAfterTrimming() {
        assertThrows(IllegalArgumentException.class,
                () -> new CertifiedAircraftModelNames(
                        List.of("A320", "  A320  ")
                ));
    }

    @Test
    void equalsIsReflexive() {
        CertifiedAircraftModelNames models =
                new CertifiedAircraftModelNames(List.of("A320"));

        assertEquals(models, models);
    }

    @Test
    void equalsReturnsFalseForNull() {
        CertifiedAircraftModelNames models =
                new CertifiedAircraftModelNames(List.of("A320"));

        assertNotEquals(null, models);
    }

    @Test
    void equalsReturnsFalseForDifferentType() {
        CertifiedAircraftModelNames models =
                new CertifiedAircraftModelNames(List.of("A320"));

        assertNotEquals("A320", models);
    }

    @Test
    void differentModelListsAreNotEqual() {
        CertifiedAircraftModelNames a =
                new CertifiedAircraftModelNames(List.of("A320"));

        CertifiedAircraftModelNames b =
                new CertifiedAircraftModelNames(List.of("B737"));

        assertNotEquals(a, b);
    }

    @Test
    void differentOrderProducesDifferentObject() {
        CertifiedAircraftModelNames a =
                new CertifiedAircraftModelNames(List.of("A320", "B737"));

        CertifiedAircraftModelNames b =
                new CertifiedAircraftModelNames(List.of("B737", "A320"));

        assertNotEquals(a, b);
    }

    @Test
    void hashCodeIsConsistent() {
        CertifiedAircraftModelNames models =
                new CertifiedAircraftModelNames(List.of("A320", "B737"));

        int hash = models.hashCode();

        for (int i = 0; i < 10; i++) {
            assertEquals(hash, models.hashCode());
        }
    }

    @Test
    void singleModelIsAccepted() {
        CertifiedAircraftModelNames models =
                new CertifiedAircraftModelNames(List.of("A320"));

        assertEquals(1, models.modelNames().size());
        assertEquals("A320", models.modelNames().get(0));
    }

    @Test
    void largeNumberOfModelsIsAccepted() {
        CertifiedAircraftModelNames models =
                new CertifiedAircraftModelNames(
                        List.of("A320","A321","A330","A350","B737","B747","B777","B787")
                );

        assertEquals(8, models.modelNames().size());
    }

    @Test
    void constructorDefensivelyCopiesInputList() {
        List<String> original = new ArrayList<>();
        original.add("A320");

        CertifiedAircraftModelNames models =
                new CertifiedAircraftModelNames(original);

        original.add("B737");

        assertEquals(List.of("A320"), models.modelNames());
    }

    @Test
    void returnedListCanBeReadMultipleTimes() {
        CertifiedAircraftModelNames models =
                new CertifiedAircraftModelNames(List.of("A320", "B737"));

        assertEquals(2, models.modelNames().size());
        assertEquals(2, models.modelNames().size());
        assertEquals(2, models.modelNames().size());
    }

    @Test
    void rejectsModelThatBecomesBlankAfterTrim() {
        assertThrows(IllegalArgumentException.class,
                () -> new CertifiedAircraftModelNames(List.of("   ")));
    }

    @Test
    void toStringIsStableAndNonEmpty() {
        CertifiedAircraftModelNames models =
                new CertifiedAircraftModelNames(List.of("A320", "B737"));

        String str = models.toString();

        assertNotNull(str);
        assertFalse(str.isBlank());
    }

    @Test
    void constructorTrimsAndNormalizesAllInputs() {
        CertifiedAircraftModelNames models =
                new CertifiedAircraftModelNames(List.of(" a320 ", " b737 "));

        assertEquals(List.of("a320", "b737"), models.modelNames());
    }

    @Test
    void listIsIndependentlyStoredNotAliased() {
        List<String> input = new ArrayList<>();
        input.add("A320");

        CertifiedAircraftModelNames models = new CertifiedAircraftModelNames(input);

        input.set(0, "B737");

        assertEquals("A320", models.modelNames().get(0));
    }


    @Test
    void modelNamesReturnedListIsUnmodifiableDeepCheck() {
        CertifiedAircraftModelNames models =
                new CertifiedAircraftModelNames(List.of("A320", "B737"));

        List<String> list = models.modelNames();

        assertThrows(UnsupportedOperationException.class, () -> list.clear());
        assertThrows(UnsupportedOperationException.class, () -> list.remove(0));
        assertThrows(UnsupportedOperationException.class, () -> list.add("A380"));
    }

    @Test
    void equalsHandlesNullInternalStateSafely() {
        CertifiedAircraftModelNames models =
                new CertifiedAircraftModelNames(List.of("A320"));

        assertNotEquals(models, null);
    }

    @Test
    void constructorRejectsListWithOnlyWhitespaceVariants() {
        assertThrows(IllegalArgumentException.class,
                () -> new CertifiedAircraftModelNames(List.of("   ", "\t", "\n")));
    }

    @Test
    void constructorRejectsMixedValidAndInvalidAfterTrim() {
        assertThrows(IllegalArgumentException.class,
                () -> new CertifiedAircraftModelNames(List.of("A320", "   ", "B737")));
    }

    @Test
    void constructorAcceptsCaseSensitiveDistinctModels() {
        CertifiedAircraftModelNames models =
                new CertifiedAircraftModelNames(List.of("A320", "a320"));

        assertEquals(2, models.modelNames().size());
        assertTrue(models.modelNames().contains("A320"));
        assertTrue(models.modelNames().contains("a320"));
    }

    @Test
    void hashCodeDoesNotChangeAfterMultipleCalls() {
        CertifiedAircraftModelNames models =
                new CertifiedAircraftModelNames(List.of("A320", "B737"));

        int h1 = models.hashCode();
        int h2 = models.hashCode();
        int h3 = models.hashCode();

        assertEquals(h1, h2);
        assertEquals(h2, h3);
    }

    @Test
    void toStringContainsClassNameOrHint() {
        CertifiedAircraftModelNames models =
                new CertifiedAircraftModelNames(List.of("A320"));

        String str = models.toString();

        assertTrue(str.contains("A320") || str.toLowerCase().contains("model"));
    }

    @Test
    void supportsSingleWhitespaceAroundValidModel() {
        CertifiedAircraftModelNames models =
                new CertifiedAircraftModelNames(List.of("  A320  "));

        assertEquals(List.of("A320"), models.modelNames());
    }

    @Test
    void constructorDoesNotMutateInputListOrder() {
        List<String> input = new ArrayList<>();
        input.add("A320");
        input.add("B737");

        new CertifiedAircraftModelNames(input);

        assertEquals("A320", input.get(0));
        assertEquals("B737", input.get(1));
    }

    @Test
    void modelNamesIsStableAcrossMultipleCallsAfterConstruction() {
        CertifiedAircraftModelNames models =
                new CertifiedAircraftModelNames(List.of("A320", "B737"));

        List<String> first = models.modelNames();
        List<String> second = models.modelNames();

        assertEquals(first, second);
        assertEquals(first, List.of("A320", "B737"));
        assertEquals(second, List.of("A320", "B737"));
    }
}