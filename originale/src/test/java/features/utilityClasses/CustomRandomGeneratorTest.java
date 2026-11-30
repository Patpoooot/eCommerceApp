package features.utilityClasses;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CustomRandomGeneratorTest {

    @Test
    void certainOutcomeIsReturned() {
        float result = CustomRandomGenerator.generateNumber(
                new float[]{15f}, new float[]{1f});

        assertEquals(15f, result, 0.001f);
    }

    @Test
    void zeroProbabilityOutcomeIsNotSelected() {
        // Probabilities of zero and one make this random method deterministic.
        float result = CustomRandomGenerator.generateNumber(
                new float[]{10f, 20f}, new float[]{0f, 1f});

        assertEquals(20f, result, 0.001f);
    }

    @Test
    void differentArrayLengthsAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> CustomRandomGenerator.generateNumber(
                        new float[]{10f, 20f}, new float[]{1f}));
    }

    @Test
    void emptyArraysAreRejectedClearly() {
        // Invalid input should produce a validation error, not an indexing error.
        assertThrows(IllegalArgumentException.class,
                () -> CustomRandomGenerator.generateNumber(
                        new float[]{}, new float[]{}));
    }
}
