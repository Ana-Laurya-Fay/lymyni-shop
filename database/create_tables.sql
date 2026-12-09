-- create_tables.sql
USE lymyni_shop;
GO

-- Drop children before parents so the script can be re-run
DROP TABLE IF EXISTS payment, invoice, order_item, orders,
                     product, customer, vendor, category, app_user;
GO

CREATE TABLE app_user (
    id            INT IDENTITY(1,1) PRIMARY KEY,
    username      NVARCHAR(50)  NOT NULL CONSTRAINT uq_app_user_username UNIQUE,
    password_hash NVARCHAR(100) NOT NULL,
    role          NVARCHAR(20)  NOT NULL
                  CONSTRAINT ck_app_user_role CHECK (role IN ('ADMIN','VENDOR','CUSTOMER')),
    enabled       BIT NOT NULL DEFAULT 1
);

CREATE TABLE vendor (
    id      INT IDENTITY(1,1) PRIMARY KEY,
    user_id INT NOT NULL
            CONSTRAINT uq_vendor_user UNIQUE
            CONSTRAINT fk_vendor_user REFERENCES app_user(id),
    name    NVARCHAR(100) NOT NULL,
    email   NVARCHAR(254) NOT NULL CONSTRAINT uq_vendor_email UNIQUE,
    active  BIT NOT NULL DEFAULT 1
);

CREATE TABLE category (
    id   INT IDENTITY(1,1) PRIMARY KEY,
    name NVARCHAR(50) NOT NULL CONSTRAINT uq_category_name UNIQUE
);
CREATE TABLE customer (
    id         INT IDENTITY(1,1) PRIMARY KEY,
    user_id    INT NOT NULL
               CONSTRAINT uq_customer_user UNIQUE
               CONSTRAINT fk_customer_user REFERENCES app_user(id),
    first_name NVARCHAR(50)  NOT NULL,
    last_name  NVARCHAR(50)  NOT NULL,
    email      NVARCHAR(254) NOT NULL CONSTRAINT uq_customer_email UNIQUE,
    phone      NVARCHAR(20)  NULL
);

CREATE TABLE product (
    id          INT IDENTITY(1,1) PRIMARY KEY,
    vendor_id   INT NOT NULL CONSTRAINT fk_product_vendor   REFERENCES vendor(id),
    category_id INT NOT NULL CONSTRAINT fk_product_category REFERENCES category(id),
    sku         NVARCHAR(50)  NOT NULL CONSTRAINT uq_product_sku UNIQUE,
    name        NVARCHAR(100) NOT NULL,
    description NVARCHAR(500) NULL,
    price       DECIMAL(10,2) NOT NULL CONSTRAINT ck_product_price    CHECK (price > 0),
    quantity    INT           NOT NULL CONSTRAINT ck_product_quantity CHECK (quantity >= 0),
    status      NVARCHAR(20)  NOT NULL CONSTRAINT df_product_status DEFAULT 'IN_STOCK'
                CONSTRAINT ck_product_status CHECK (status IN ('IN_STOCK','OUT_OF_STOCK')),
    level       NVARCHAR(20)  NULL   -- classes only
                CONSTRAINT ck_product_level CHECK (level IN ('BEGINNER','INTERMEDIATE','ADVANCED')),
    starts_at   DATETIME2     NULL   -- classes only
);

CREATE TABLE orders (
    id          INT IDENTITY(1,1) PRIMARY KEY,
    customer_id INT NOT NULL CONSTRAINT fk_orders_customer REFERENCES customer(id),
    order_date  DATETIME2 NOT NULL CONSTRAINT df_orders_date DEFAULT SYSDATETIME(),
    status      NVARCHAR(20) NOT NULL CONSTRAINT df_orders_status DEFAULT 'PAID'
                CONSTRAINT ck_orders_status CHECK (status IN ('PENDING','PAID','CANCELLED')),
    total       DECIMAL(12,2) NOT NULL CONSTRAINT ck_orders_total CHECK (total >= 0)
);

CREATE TABLE order_item (
    id         INT IDENTITY(1,1) PRIMARY KEY,
    order_id   INT NOT NULL CONSTRAINT fk_order_item_order   REFERENCES orders(id),
    product_id INT NOT NULL CONSTRAINT fk_order_item_product REFERENCES product(id),
    quantity   INT           NOT NULL CONSTRAINT ck_order_item_quantity CHECK (quantity > 0),
    unit_price DECIMAL(10,2) NOT NULL CONSTRAINT ck_order_item_price    CHECK (unit_price > 0),
    CONSTRAINT uq_order_item UNIQUE (order_id, product_id)
);

CREATE TABLE invoice (
    id             INT IDENTITY(1,1) PRIMARY KEY,
    order_id       INT NOT NULL
                   CONSTRAINT uq_invoice_order UNIQUE
                   CONSTRAINT fk_invoice_order REFERENCES orders(id),
    invoice_number NVARCHAR(30)  NOT NULL CONSTRAINT uq_invoice_number UNIQUE,
    issued_at      DATETIME2     NOT NULL CONSTRAINT df_invoice_issued DEFAULT SYSDATETIME(),
    amount         DECIMAL(12,2) NOT NULL CONSTRAINT ck_invoice_amount CHECK (amount >= 0)
);

CREATE TABLE payment (
    id        INT IDENTITY(1,1) PRIMARY KEY,
    order_id  INT NOT NULL CONSTRAINT fk_payment_order REFERENCES orders(id),
    method    NVARCHAR(20)  NOT NULL
              CONSTRAINT ck_payment_method CHECK (method IN ('CREDIT_CARD','BANK')),
    amount    DECIMAL(12,2) NOT NULL CONSTRAINT ck_payment_amount CHECK (amount > 0),
    paid_at   DATETIME2     NOT NULL CONSTRAINT df_payment_paid DEFAULT SYSDATETIME(),
    reference NVARCHAR(50)  NULL     -- last 4 digits or masked account only
);

-- Indexes on foreign keys make joins faster
CREATE INDEX ix_product_vendor     ON product(vendor_id);
CREATE INDEX ix_product_category   ON product(category_id);
CREATE INDEX ix_orders_customer    ON orders(customer_id);
CREATE INDEX ix_order_item_product ON order_item(product_id);
CREATE INDEX ix_payment_order      ON payment(order_id);