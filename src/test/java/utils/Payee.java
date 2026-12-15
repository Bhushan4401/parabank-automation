package utils;

/** Bill pay ke liye payee ka data. */
public class Payee {
    public final String name;
    public final String street;
    public final String city;
    public final String state;
    public final String zipCode;
    public final String phone;
    public final String accountNumber;

    public Payee(String name, String street, String city, String state, String zipCode,
                 String phone, String accountNumber) {
        this.name = name;
        this.street = street;
        this.city = city;
        this.state = state;
        this.zipCode = zipCode;
        this.phone = phone;
        this.accountNumber = accountNumber;
    }
}
