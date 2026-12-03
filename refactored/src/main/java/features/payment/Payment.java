package features.payment;

import features.utilityClasses.CustomRandomGenerator;

import java.util.Scanner;
import java.util.function.DoublePredicate;

public class Payment implements PaymentGateway {
    private final Scanner input;
    private final DoublePredicate creditCheck;

    public Payment(Scanner input) {
        this(input, Payment::simulateCreditCheck);
    }

    public Payment(Scanner input, DoublePredicate creditCheck) {
        this.input = input;
        this.creditCheck = creditCheck;
    }

    @Override
    public boolean pay(float amount) {
        if (!collectPaymentInformation()) {
            return false;
        }

        if (!creditCheck.test(amount)) {
            System.out.println(
                    "Not enough credit in your cc maybe try generating a promotion discount :D");
            return false;
        }

        return true;
    }

    private boolean collectPaymentInformation() {
        System.out.println("Enter credit card information:");
        System.out.print("Card Number: ");
        String cardNumber = input.nextLine();
        System.out.print("Expiration Date: ");
        String expirationDate = input.nextLine();
        System.out.print("CVV: ");
        String cvv = input.nextLine();

        if (!isValidPaymentInformation(cardNumber, expirationDate, cvv)) {
            System.out.println("Invalid payment information. Payment failed.");
            return false;
        }

        System.out.println("Payment information is valid.");
        return true;
    }

    private static boolean isValidPaymentInformation(String cardNumber, String expirationDate, String cvv) {
        return !cardNumber.isEmpty() && !expirationDate.isEmpty() && !cvv.isEmpty();
    }

    private static boolean simulateCreditCheck(double amount) {
        float[] amounts = {(float) amount, 0f};
        float[] probabilities = {0.5f, 0.5f};
        return CustomRandomGenerator.generateNumber(amounts, probabilities) != 0f;
    }
}
