package com.daniel.customerplatform.customer.models;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "customers")
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Version
    private Long version;
    @Column(name = "first_name", nullable = false)
    private String firstName;
    @Column(name = "last_name", nullable = false)
    private String lastName;
    @Column(name = "email", nullable = false)
    private String email;
    @Column(name = "phone_number", nullable = false)
    private String phoneNumber;
    @Column(name = "date_of_birth", nullable = false)
    private LocalDate dateOfBirth;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
    @Enumerated(EnumType.STRING)
    @Column(name = "customer_status", nullable = false)
    private CustomerStatus customerStatus;
    @Column(name = "preferred_time_zone", nullable = false)
    private String preferredTimeZone;
    @Column(name = "language", nullable = false)
    private String language;
    @Column(name = "marketing_opt_in", nullable = false)
    private Boolean marketingOptIn;
    @ElementCollection
    @CollectionTable(
            name = "customer_tags",
            joinColumns = @JoinColumn(name = "customer_id")
    )
    @Column(name = "tag", nullable = false)
    private Set<String> tags = new HashSet<>();
    @OneToMany(
            mappedBy = "customer",
            cascade = {CascadeType.PERSIST, CascadeType.MERGE}
    )
    private Collection<Address> addresses = new ArrayList<>();

//Helper methods

    public void addAddress(Address address) {

        Customer currentOwner = address.getCustomer();
        if(currentOwner != null && currentOwner != this){
            throw new IllegalArgumentException("Address already belongs to another customer");
        } else {
            this.addresses.add(address);
            address.setCustomer(this);
        }
    }
}