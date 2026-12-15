package utils;

import java.util.concurrent.ThreadLocalRandom;

/** Har baar naya, unique data banata hai taaki "username already exists" kabhi na aaye. */
public final class TestData {

    public static final String PASSWORD = "Test@1234";

    private TestData() {
    }

    public static Customer newCustomer() {
        ThreadLocalRandom r = ThreadLocalRandom.current();
        String unique = Long.toString(System.currentTimeMillis(), 36) + r.nextInt(100, 1000);
        String ssn = String.valueOf(r.nextLong(100_000_000L, 999_999_999L));
        String phone = "555" + r.nextInt(1_000_000, 9_999_999);
        return new Customer("Auto", "Tester", "12 Test Street", "Testville", "NY", "10001",
                phone, ssn, "qa" + unique, PASSWORD);
    }

    public static Payee newPayee() {
        return new Payee("Electric Company", "5 Power Avenue", "Voltcity", "CA", "90001",
                "5559876543", "12345");
    }
}
