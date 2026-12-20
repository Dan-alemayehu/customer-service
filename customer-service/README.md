# Customer Service

A Java and Spring Boot portfolio project that will provide an authoritative source of customer profile information for a larger microservices platform.

## Overview

When services independently maintain customer details, their copies can become inconsistent. Customer Service will own the current customer profile, including names, contact details, addresses, and preferences.

Other services will retrieve profiles through REST APIs or consume customer-change events through Kafka. Downstream services may keep local copies where appropriate. Historical records, such as the email recorded when an order was placed, remain the responsibility of the service that owns those records.

## Current Progress

- Spring Boot application runs locally.
- A practice `GET /welcome` endpoint returns `Customer Service is running`.
- `Customer` and `Address` are mapped as JPA entities.
- `CustomerStatus` defines `ACTIVE`, `INACTIVE`, and `DELETED`.
- The `addAddress` helper maintains both sides of the relationship
  and rejects addresses owned by another customer.
- `CustomerRepository` extends `JpaRepository<Customer, UUID>`.
- PostgreSQL stores customers, addresses, and customer tags.
- Flyway manages schema creation through a versioned SQL migration.
- Partial unique indexes enforce email and phone number uniqueness
  among non-deleted customers and at most one primary address per customer.
- Hibernate validates entity mappings against the database schema.
- A repository integration test passes against a separate local
  PostgreSQL test database, verifying a customer, primary address,
  and tag can be saved and reloaded after clearing the persistence context.

The full customer CRUD API and remaining business rules are still
in development. Testcontainers testing is deferred until Docker is installed.

## Local Database Setup

### Prerequisites

- Java 17
- PostgreSQL 17
- pgAdmin or another PostgreSQL client

The commands below assume your terminal is in the application directory
containing `pom.xml`, `mvnw`, and `mvnw.cmd`.

### Create the Databases

Using a PostgreSQL administrator connection in pgAdmin:

1. Create a login role named `customer_app` with a password.
2. Create a database named `customer_service`, owned by `customer_app`.
3. Create a database named `customer_service_test`, also owned by
   `customer_app`.

Leave both databases empty. Flyway creates the tables automatically.

The local configuration uses PostgreSQL on port `5433`. Adjust the
connection URLs if your installation uses another port.

### Configure the Application

`src/main/resources/application.properties` contains:

```properties
spring.application.name=customer-service
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5433/customer_service}
spring.datasource.username=${DB_USERNAME:customer_app}
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=validate
```

Set `DB_PASSWORD` to the password for the `customer_app` role.

In IntelliJ:

1. Open **Run → Edit Configurations**.
2. Select **CustomerServiceApplication**.
3. Open **Environment variables**, using **Modify options** if needed.
4. Add `DB_PASSWORD` and its value.
5. Apply the changes and run the application.

Do not commit database passwords or run configurations containing them.

### Run from a Terminal

Set `DB_PASSWORD` in the terminal environment before running these commands.

Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

macOS or Linux:

```bash
./mvnw spring-boot:run
```

The application listens on port `8080` by default.

## Database Migrations

Flyway applies SQL migrations from:

```text
src/main/resources/db/migration
```

`V1__create_customer_schema.sql` creates the `customers`, `addresses`,
and `customer_tags` tables, including constraints and indexes.

Flyway records applied migrations in `flyway_schema_history`.
Hibernate uses `ddl-auto=validate` to check entity mappings without
creating or modifying the schema.

Once a migration has been applied, add subsequent schema changes in a
new migration, such as `V2__add_customer_field.sql`, rather than editing
the applied migration.

## Running the Repository Integration Test

The repository test uses the `test` profile and a separate database:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5433/customer_service_test
spring.datasource.username=customer_app
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=validate
spring.flyway.enabled=true
```

These settings are stored in:

```text
src/test/resources/application-test.properties
```

Before running the test:

1. Start PostgreSQL.
2. Confirm `customer_service_test` exists and is owned by `customer_app`.
3. Set `DB_PASSWORD` in the test's JUnit run configuration.
   Application run-configuration variables do not automatically carry
   over to JUnit configurations.

Run `CustomerRepositoryTest` in IntelliJ, or use a terminal with
`DB_PASSWORD` set.

Windows PowerShell:

```powershell
.\mvnw.cmd "-Dtest=CustomerRepositoryTest" test
```

macOS or Linux:

```bash
./mvnw -Dtest=CustomerRepositoryTest test
```

The test saves a customer with a primary address and a tag, flushes
the changes, clears the persistence context, and reloads the customer
to verify the stored values and relationships.

Test data is rolled back after each test. Flyway's schema changes remain.
Testcontainers support is planned after Docker is installed.

## Index Design

| Index or key | Purpose |
|---|---|
| Unique email index for non-deleted customers | Prevents duplicate emails among `ACTIVE` and `INACTIVE` customers while allowing reuse after deletion. |
| Unique phone number index for non-deleted customers | Prevents duplicate phone numbers among non-deleted customers while allowing reuse after deletion. |
| Index on `addresses.customer_id` | Supports looking up all addresses belonging to a customer. |
| Unique index on `addresses.customer_id` where `primary_indicator = TRUE` | Enforces at most one primary address per customer. It does not enforce at least one. |
| Composite primary key on `customer_tags(customer_id, tag)` | Prevents duplicate tags for the same customer and supports looking up their tags. |

Unique indexes enforce their rules even when concurrent requests
attempt to save conflicting data.

## Planned Features

- Customer CRUD, partial updates, validation, and soft deletion.
- Search with multiple filters, pagination, and sorting.
- PostgreSQL persistence with Flyway migrations and database constraints.
- Optimistic locking for concurrent updates.
- Kafka customer events and reliable publishing through a transactional outbox.
- Redis caching and rate limiting.
- JWT authentication with administrator and read-only service roles.
- OpenAPI documentation, automated behavior tests, metrics, and structured logging.
- Docker Compose, Prometheus, Grafana, and GitHub Actions.

Performance targets will be evaluated through load testing; no throughput or latency guarantees have been established yet.

## Technology

Currently used:

- Java 17 (developed using Amazon Corretto 17).
- Spring Boot 4.1.2.
- Spring Web MVC and Validation.
- Maven with the Maven Wrapper.
- Lombok.
- JUnit and Spring Boot testing support.

IntelliJ IDEA is the development IDE, but is not required to run the project.

## Prerequisites

- JDK 17, with `JAVA_HOME` configured for terminal use.
- Internet access for downloading Maven and project dependencies on the first run.
- A copy of this repository.

A separate Maven installation is not required because the Maven Wrapper is included. No database, Kafka, or Redis instance is required at this checkpoint.

## Running Locally

Open a terminal in the project root: the directory containing `pom.xml` and the Maven Wrapper files.

### Windows PowerShell

```powershell
.\mvnw.cmd spring-boot:run
```

### macOS or Linux

```bash
./mvnw spring-boot:run
```

Alternatively, run `CustomerServiceApplication` from IntelliJ.

Once startup completes, visit [http://localhost:8080/welcome](http://localhost:8080/welcome). The expected response is:

```text
Customer Service is running
```

The default port is `8080`. The root path `/` does not currently have an application endpoint. Stop the terminal-run application with `Ctrl+C`.

## Running Tests

From the same project root:

### Windows PowerShell

```powershell
.\mvnw.cmd test
```

### macOS or Linux

```bash
./mvnw test
```

The generated `contextLoads` test checks that Spring can load the application context. It does not yet verify the welcome response, customer business rules, or the address helper. Those need dedicated tests as implementation progresses.

The latest shared IntelliJ test run loaded the context and finished with exit code `0`.

## Initial Domain Model

`Customer` contains a UUID identifier, version, name, email, phone number, date of birth, creation and update timestamps, status, preferred time zone, language, marketing preference, tags, and associated addresses.

`Address` contains an identifier, address lines, city, state or region, postal code, country code, primary indicator, and a reference to its customer.

The intended relationship is one customer to multiple addresses, with each address belonging to one customer. Database mapping and the ER diagram will be added in the next design steps.

## Design Decisions

### Customer identity and ownership

Customer UUIDs identify customer records across services. Email is a changeable contact detail and must not be used as the permanent identity linking historical records.

### Addresses

Every customer must have a primary address. Changing the primary address retains the previous address as an additional address unless removal is explicitly requested. Removing an address must not leave the customer without a primary address; a replacement must be designated in the same operation when necessary.

Only one address per customer may be primary. The model currently represents this with an address-level primary indicator; enforcement will be implemented later.

### Soft deletion and reads

Deleting a customer changes their status to `DELETED` rather than physically deleting the customer record. Ordinary `GET /customers/{id}` requests will return `404 Not Found` for deleted customers. Deleted records will remain available through explicitly requested, authorized internal search.

### Email reuse

A new customer may reuse the email of a deleted customer, but receives a new UUID. Reusing an email must never grant access to the old customer's records. Duplicate email addresses remain prohibited among non-deleted customers.

### Update behavior

`PUT` replaces the editable profile and requires all mandatory fields. `PATCH` changes only supplied fields. Both must validate the resulting profile. Server-managed fields, such as the customer ID and creation timestamp, are not freely replaceable by clients.

Omitted PATCH fields remain unchanged. Explicit nulls must be distinguished from omitted fields and validated according to whether the field is optional.

### Data types

Phone numbers, postal codes, and country codes are strings because they represent identifiers rather than quantities. Birth dates use `LocalDate`; creation and update timestamps use `Instant`. Tags use a set to represent multiple labels without duplicates.

## Open Questions

- May a new customer reuse a phone number belonging to a deleted customer?
- Which roles may search deleted records, and how will that access be requested?
- Will restoring a deleted customer be supported? If so, how will email conflicts be handled?
- Which profile fields, beyond the primary address, are required at creation?
- Which fields may be explicitly cleared through PATCH?
- What operations are permitted for `INACTIVE` customers?
- Are changes to saved addresses retained as history? Address history is not part of the current implementation.

## Project Status

This is an early-stage portfolio and learning project. It is not production-ready. This README will evolve as features are implemented and verified.
