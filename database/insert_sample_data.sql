USE lymyni_shop;
GO

-- Test accounts: all use the password Test1234!  (BCrypt hash below, never plain text)
DECLARE @pw NVARCHAR(100) = '$2a$10$2J/eYu6c1s9lkBY41nfQcej.p.f2u2U0W0IugVpEnIBBv58kPl.tC';

INSERT INTO app_user (username, password_hash, role) VALUES
 ('admin',  @pw, 'ADMIN'),
 ('lymyni', @pw, 'VENDOR'),
 ('mika',   @pw, 'VENDOR'),
 ('rio',    @pw, 'VENDOR'),
 ('emma',   @pw, 'CUSTOMER'),
 ('noah',   @pw, 'CUSTOMER'),
 ('chloe',  @pw, 'CUSTOMER');

INSERT INTO vendor (user_id, name, email) VALUES
 ((SELECT id FROM app_user WHERE username = 'lymyni'), 'Lymyni Face & Body Art', 'lymyni@example.com'),
 ((SELECT id FROM app_user WHERE username = 'mika'),   'Mika Arts',              'mika@example.com'),
 ((SELECT id FROM app_user WHERE username = 'rio'),    'Rio Body Art',           'rio@example.com');

INSERT INTO customer (user_id, first_name, last_name, email, phone) VALUES
 ((SELECT id FROM app_user WHERE username = 'emma'),  'Emma',  'Tremblay', 'emma@example.com',  '514-555-0101'),
 ((SELECT id FROM app_user WHERE username = 'noah'),  'Noah',  'Gagnon',   'noah@example.com',  '514-555-0102'),
 ((SELECT id FROM app_user WHERE username = 'chloe'), 'Chloe', 'Roy',      'chloe@example.com', NULL);

INSERT INTO category (name) VALUES ('Stencils'), ('Group Classes'), ('Private Classes');

DECLARE @lym INT = (SELECT id FROM vendor WHERE email = 'lymyni@example.com');
DECLARE @mik INT = (SELECT id FROM vendor WHERE email = 'mika@example.com');
DECLARE @rio INT = (SELECT id FROM vendor WHERE email = 'rio@example.com');
DECLARE @stn INT = (SELECT id FROM category WHERE name = 'Stencils');
DECLARE @grp INT = (SELECT id FROM category WHERE name = 'Group Classes');
DECLARE @prv INT = (SELECT id FROM category WHERE name = 'Private Classes');

INSERT INTO product (vendor_id, category_id, sku, name, description, price, quantity, level, starts_at) VALUES
 (@lym, @stn, 'STN-BUT-01', 'Butterfly wings stencil set', 'Reusable, 3 sizes',          12.50, 25, NULL, NULL),
 (@lym, @stn, 'STN-TIG-01', 'Tiger face stencil',          'Kids favourite',              9.00,  0, NULL, NULL),
 (@lym, @stn, 'STN-FLO-01', 'Floral swirl stencil pack',   '5 stencils',                 15.00, 10, NULL, NULL),
 (@mik, @stn, 'STN-GAL-01', 'Galaxy splash stencil',       'Guest artist: Mika',         11.00,  8, NULL, NULL),
 (@rio, @stn, 'STN-TRB-01', 'Tribal line stencil',         'Guest artist: Rio',          10.00, 12, NULL, NULL),
 (@lym, @grp, 'CLS-BEG-0117', 'Beginner face painting (group)',   '3 h, kit included', 45.00, 8, 'BEGINNER',     '2027-01-17T13:00:00'),
 (@lym, @grp, 'CLS-INT-0124', 'Intermediate body painting (group)','3 h',              65.00, 6, 'INTERMEDIATE', '2027-01-24T13:00:00'),
 (@lym, @grp, 'CLS-ADV-0131', 'Advanced festival looks (group)',  '4 h, almost full',  85.00, 2, 'ADVANCED',     '2027-01-31T13:00:00'),
 (@lym, @prv, 'CLS-PRV-0120', 'Private lesson (1-on-1)',          '2 h, any level',   120.00, 1, 'BEGINNER',     '2027-01-20T18:00:00');

-- One complete sample purchase: Emma buys 2 butterfly sets + 1 beginner class seat
DECLARE @order_id INT;
INSERT INTO orders (customer_id, status, total)
VALUES ((SELECT id FROM customer WHERE email = 'emma@example.com'), 'PAID', 70.00);
SET @order_id = SCOPE_IDENTITY();

INSERT INTO order_item (order_id, product_id, quantity, unit_price) VALUES
 (@order_id, (SELECT id FROM product WHERE sku = 'STN-BUT-01'),   2, 12.50),
 (@order_id, (SELECT id FROM product WHERE sku = 'CLS-BEG-0117'), 1, 45.00);

INSERT INTO invoice (order_id, invoice_number, amount) VALUES (@order_id, 'INV-2026-0001', 70.00);
INSERT INTO payment (order_id, method, amount, reference) VALUES (@order_id, 'CREDIT_CARD', 70.00, '**** 4242');
GO