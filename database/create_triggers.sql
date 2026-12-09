USE lymyni_shop;
GO

CREATE OR ALTER TRIGGER trg_product_stock_status
ON dbo.product
AFTER INSERT, UPDATE
AS
BEGIN
    SET NOCOUNT ON;
    IF NOT UPDATE(quantity) RETURN;

    -- Joins on "inserted" so it handles 1 row or 100 rows in one statement
    UPDATE p
    SET    p.status = CASE WHEN i.quantity = 0 THEN 'OUT_OF_STOCK'
                           ELSE 'IN_STOCK' END
    FROM   dbo.product AS p
    JOIN   inserted    AS i ON i.id = p.id;
END;
GO