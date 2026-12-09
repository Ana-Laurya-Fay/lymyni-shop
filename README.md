# Lymyni's Online Shop — E-Commerce Transactional Web App

Online shop for a face- and body-painting artist: she sells stencils (her own
and guest artists') and seats in group and private classes, from beginner to advanced.
Course project for 420-951-VA Transactional Web Applications, Vanier College.

## Quiz 1 deliverable: database

- Conceptual schema: [database/docs/conceptual-schema.png](database/docs/conceptual-schema.png)
- Logical schema: [database/docs/logical-schema.png](database/docs/logical-schema.png)
- Physical implementation: SQL Server scripts in `database/`
  ([tables created](database/docs/tables-created.png))
- Every table's `id` is auto-generated with `IDENTITY(1,1)`.

## Database setup

Requirements: Microsoft SQL Server (tested on SQL Server 2025) and SSMS.

Run the scripts in this order:

1. `database/create_database.sql`
2. `database/create_tables.sql`
3. `database/create_triggers.sql`
4. `database/insert_sample_data.sql`

## Trigger demo

`trg_product_stock_status` sets `status` to `OUT_OF_STOCK` when `quantity` is 0
and `IN_STOCK` otherwise. It joins on the `inserted` table, so one UPDATE can
change many products at once. Run `database/test_trigger.sql` to see it
([result](database/docs/trigger-test.png)).

## Test accounts (demo data only)

| Username | Role     | Password  |
|----------|----------|-----------|
| admin    | ADMIN    | Test1234! |
| lymyni   | VENDOR   | Test1234! |
| emma     | CUSTOMER | Test1234! |

Passwords are stored only as BCrypt hashes.

## Known limitations

- Payment is simulated; no real payment gateway.
- Event bookings (birthdays, festivals, photo shoots) are a future feature.