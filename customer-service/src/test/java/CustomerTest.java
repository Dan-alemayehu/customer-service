import com.daniel.customerplatform.customer.models.Address;
import com.daniel.customerplatform.customer.models.Customer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CustomerTest {
    @Test
    void rejectsAddressAlreadyOwnedByAnotherCustomer() {
        Customer first = new Customer();
        Customer second = new Customer();
        Address address = new Address();

        first.addAddress(address);

        assertThrows(IllegalArgumentException.class, () -> second.addAddress(address));
        assertSame(first, address.getCustomer());
        assertTrue(first.getAddresses().contains(address));
        assertTrue(second.getAddresses().isEmpty());
    }
}
