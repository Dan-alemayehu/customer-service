package com.daniel.customerplatform.customer.repositories;

import com.daniel.customerplatform.customer.models.Address;
import com.daniel.customerplatform.customer.models.Customer;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;

import static com.daniel.customerplatform.customer.models.CustomerStatus.ACTIVE;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
public class CustomerRepositoryTest {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void savesAndReloadsCustomerWithAddressAndTags(){
        Customer customer = new Customer();
        customer.setFirstName("Bob");
        customer.setLastName("Smith");
        customer.setEmail("bob@gmail.com");
        customer.setPhoneNumber("1234567890");
        customer.setDateOfBirth(LocalDate.of(1980, 1, 1));
        customer.setCreatedAt(Instant.now());
        customer.setUpdatedAt(Instant.now());
        customer.setCustomerStatus(ACTIVE);
        customer.setPreferredTimeZone("America/New_York");
        customer.setLanguage("English");
        customer.setMarketingOptIn(false);
        customer.getTags().add("vip");

        Address address = new Address();
        address.setAddressLine1("123 Main St");
        address.setAddressLine2("Apt. 1");
        address.setCity("New York");
        address.setState("NY");
        address.setPostalCode("12345");
        address.setCountryCode("US");
        address.setPrimaryIndicator(true);

        customer.addAddress(address);

        customerRepository.saveAndFlush(customer);
        entityManager.clear();

        Customer reloaded = customerRepository.findById(customer.getId())
                .orElseThrow();
        assertEquals("bob@gmail.com", reloaded.getEmail());
        assertEquals(ACTIVE, reloaded.getCustomerStatus());
        assertEquals(Set.of("vip"), reloaded.getTags());

        assertEquals(1, reloaded.getAddresses().size());

        Address reloadedAddress = reloaded.getAddresses().iterator().next();

        assertEquals(Boolean.TRUE, reloadedAddress.getPrimaryIndicator());
        assertEquals("123 Main St", reloadedAddress.getAddressLine1());
        assertEquals(reloaded.getId(), reloadedAddress.getCustomer().getId());
        assertNotNull(reloadedAddress.getId());

    }

}
