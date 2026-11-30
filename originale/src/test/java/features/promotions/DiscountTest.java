package features.promotions;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DiscountTest {

    @Test
    void generatedDiscountIsAnAllowedValue() {
        float discount = Discount.tryingToGetDiscount();

        // Check allowed outcomes without expecting one particular random draw.
        assertTrue(discount == 0f || discount == 0.15f
                || discount == 0.20f || discount == 0.50f);
    }

    @Test
    void outcomesAndProbabilitiesHaveSameLength() {
        assertEquals(Discount.getNumbersToGenerate().length,
                     Discount.getProbabilities().length);
    }

    @Test
    void probabilitiesSumToOne() {
        float[] probabilities = Discount.getProbabilities();

        assertEquals(1f, probabilities[0] + probabilities[1]
                + probabilities[2] + probabilities[3], 0.001f);
    }
}
