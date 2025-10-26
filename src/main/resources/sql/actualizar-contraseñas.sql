-- Script para actualizar contraseñas con hashes correctos
-- Este script debe ejecutarse después de que el sistema esté funcionando

-- Nota: Los hashes se generarán usando PasswordUtil.hashPassword()
-- Estos son hashes de ejemplo, se deben generar dinámicamente

-- Para generar los hashes correctos, necesitamos usar el sistema
-- Por ahora, vamos a crear un método temporal

-- Actualizar contraseña del admin (admin123)
-- UPDATE usuario SET password = 'HASH_GENERADO_PARA_admin123' WHERE username = 'admin';

-- Actualizar contraseña de dr.martinez (doctor123)  
-- UPDATE usuario SET password = 'HASH_GENERADO_PARA_doctor123' WHERE username = 'dr.martinez';

-- Actualizar contraseña de dra.lopez (doctor123)
-- UPDATE usuario SET password = 'HASH_GENERADO_PARA_doctor123' WHERE username = 'dra.lopez';

-- Actualizar contraseña de recepcion1 (recep123)
-- UPDATE usuario SET password = 'HASH_GENERADO_PARA_recep123' WHERE username = 'recepcion1';

-- Actualizar contraseñas con hashes correctos (contraseña: 123456 para todos)
UPDATE usuario SET password = 'sfcio7Aa7Yb2TX1+gqHhGajBCZNSR8EMZXk6g7GX+z4fQ8pNa4Fn9dDr4ptNkGai' WHERE username = 'admin';
UPDATE usuario SET password = 'sfcio7Aa7Yb2TX1+gqHhGajBCZNSR8EMZXk6g7GX+z4fQ8pNa4Fn9dDr4ptNkGai' WHERE username = 'dr.martinez';
UPDATE usuario SET password = 'sfcio7Aa7Yb2TX1+gqHhGajBCZNSR8EMZXk6g7GX+z4fQ8pNa4Fn9dDr4ptNkGai' WHERE username = 'dra.lopez';
UPDATE usuario SET password = 'sfcio7Aa7Yb2TX1+gqHhGajBCZNSR8EMZXk6g7GX+z4fQ8pNa4Fn9dDr4ptNkGai' WHERE username = 'recepcion1';

COMMIT;