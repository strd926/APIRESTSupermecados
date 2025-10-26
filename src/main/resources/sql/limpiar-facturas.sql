-- Script para limpiar todas las facturas y empezar desde cero (PostgreSQL)

-- Eliminar pagos de facturas (primero por la relación foreign key)
DELETE FROM pago_factura;

-- Eliminar facturas
DELETE FROM factura;

-- Reiniciar las secuencias para que empiecen desde 1 (PostgreSQL)
ALTER SEQUENCE pago_factura_id_seq RESTART WITH 1;
ALTER SEQUENCE factura_id_seq RESTART WITH 1;

-- Verificar que se eliminaron
SELECT 'Facturas restantes:' as mensaje, COUNT(*) as cantidad FROM factura
UNION ALL
SELECT 'Pagos restantes:' as mensaje, COUNT(*) as cantidad FROM pago_factura;

COMMIT;