package utils;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Generates collision-free test user and payee data for parallel and repeated test runs.
 */
public final class DataGenerator {

    private static final AtomicInteger COUNTER = new AtomicInteger(100);

    private DataGenerator() {
    }

    /**
     * Generates a unique username combining epoch millis, thread ID, and an atomic counter.
     */
    public static String uniqueUsername() {
        long timestamp = Instant.now().toEpochMilli() % 10_000_000L;
        int seq = COUNTER.incrementAndGet();
        return "pb_" + timestamp + "_" + Thread.currentThread().getId() + "_" + seq;
    }

    public static CustomerData createUniqueCustomer() {
        int seq = COUNTER.incrementAndGet();
        String username = uniqueUsername();
        String password = ConfigReader.get("default.register.password");
        return new CustomerData(
                "Alex",
                "Mercer" + seq,
                "100 Wall Street",
                "New York",
                "NY",
                "10005",
                "21255501" + (seq % 90 + 10),
                "123-45-" + (1000 + (seq % 9000)),
                username,
                password
        );
    }

    public static PayeeData createSamplePayee(String accountNumber, String amount) {
        return new PayeeData(
                "ConEdison Utility",
                "4 Irving Place",
                "New York",
                "NY",
                "10003",
                "8007526633",
                accountNumber,
                accountNumber,
                amount
        );
    }

    public record CustomerData(
            String firstName,
            String lastName,
            String street,
            String city,
            String state,
            String zipCode,
            String phone,
            String ssn,
            String username,
            String password
    ) {
    }

    public record PayeeData(
            String name,
            String street,
            String city,
            String state,
            String zipCode,
            String phone,
            String accountNumber,
            String verifyAccountNumber,
            String amount
    ) {
    }
}
