-- Semana 10: rutas públicas que le faltan a la tabla ruta del creaTablas.sql
-- (en la semana 9 estaban en PUBLIC_URLS; sin esto, para ver Consultas o filtrar
--  por categoría en el inicio hay que iniciar sesión).
-- Se puede correr más de una vez: solo inserta las que todavía no existen.
USE techshop;

INSERT INTO ruta (ruta, requiere_rol)
SELECT r.ruta, false
FROM (SELECT '/consultas/**' AS ruta
      UNION ALL SELECT '/acceso_denegado'
      UNION ALL SELECT '/error') r
WHERE NOT EXISTS (SELECT 1 FROM ruta x WHERE x.ruta = r.ruta);

-- Para comprobarlo:
SELECT r.id_ruta, r.ruta, r.requiere_rol, ro.rol
FROM ruta r LEFT JOIN rol ro ON r.id_rol = ro.id_rol
ORDER BY r.requiere_rol, r.ruta;
