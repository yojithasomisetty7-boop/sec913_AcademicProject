# PostgreSQL Database Design

## Normalized SQL Schema

The SQL service uses four normalized tables:

- `users`: one row per registered customer.
- `ticket_status`: canonical status lookup table.
- `tickets`: support ticket facts linked to a customer and status.
- `ticket_history`: append-only audit records for ticket changes.

## 1NF

Every column stores atomic values. Tickets store one category, one priority, one status reference, and one customer reference per row. History changes are modeled as separate rows instead of repeating grouped fields inside `tickets`.

## 2NF

Each non-key column depends on the full primary key of its table. For example, ticket title, category, description, priority, status, and user all depend on `tickets.id`. Status descriptions depend on `ticket_status.id`, not on a ticket.

## 3NF

Transitive dependencies are removed. Status names and descriptions live in `ticket_status`, while customer attributes live in `users`. The `tickets` table references those rows by foreign key instead of duplicating customer email or status description.

## DDL

The runnable DDL is in:

```text
backend/src/main/resources/schema.sql
```

Spring Boot also has `spring.jpa.hibernate.ddl-auto=update` for development convenience.
