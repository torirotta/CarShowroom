package network;

import model.Customer;
import model.ClientUser;
import java.io.Serializable;

public class RegistrationData implements Serializable {
    private Customer customer;
    private ClientUser user;

    public RegistrationData(Customer customer, ClientUser user) {
        this.customer = customer;
        this.user = user;
    }

    public Customer getCustomer() { return customer; }
    public ClientUser getUser() { return user; }
}
