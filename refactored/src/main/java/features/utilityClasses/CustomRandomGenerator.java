package features.utilityClasses;

import java.util.Random;

public class CustomRandomGenerator {

    public static float generateNumber(float[] numbers, float[] probabilities) {
        if (numbers.length != probabilities.length) {
            throw new IllegalArgumentException("Arrays must have the same length");
        }
        if (numbers.length == 0) {
            throw new IllegalArgumentException("Arrays must not be empty");
        }

        float[] cumulativeProbabilities = new float[probabilities.length];
        cumulativeProbabilities[0] = probabilities[0];

        for (int i = 1; i < probabilities.length; i++) {
            cumulativeProbabilities[i] = cumulativeProbabilities[i - 1] + probabilities[i];
        }

        Random random = new Random();
        float randomValue = random.nextFloat();

        for (int i = 0; i < cumulativeProbabilities.length; i++) {
            if (randomValue < cumulativeProbabilities[i]) {
                return numbers[i];
            }
        }

        // Reached only when the probabilities add up to less than 1.
        return numbers[numbers.length - 1];
    }
}
