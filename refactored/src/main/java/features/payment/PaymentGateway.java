package features.payment;

public interface PaymentGateway {
    boolean pay(float amount);
}
