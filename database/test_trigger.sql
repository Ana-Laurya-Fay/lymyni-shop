USE lymyni_shop;

-- Before: everything except the tiger stencil is IN_STOCK
SELECT sku, quantity, status FROM product ORDER BY sku;

-- Set both guest artists' stencils to 0 in ONE statement
UPDATE product
SET quantity = 0
WHERE vendor_id IN (SELECT id FROM vendor WHERE email IN ('mika@example.com', 'rio@example.com'));

-- After: STN-GAL-01 and STN-TRB-01 should both now be OUT_OF_STOCK
SELECT sku, quantity, status FROM product ORDER BY sku;
