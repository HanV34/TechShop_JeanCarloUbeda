-- Rutas que le faltan a la tabla ruta del creaTablas.sql del curso.
-- Correr UNA vez en MySQL Workbench despues de creaTablas.sql (se puede repetir sin duplicar).
--   Semana 10: rutas publicas que en la semana 9 estaban en PUBLIC_URLS
--   Semana 13: la pantalla de asignar roles usa /usuario_rol/**, pero en creaTablas.sql
--              quedo escrita como '/usuario_role/**' (sin esto cualquier usuario con
--              sesion podria dar o quitar roles).
USE techshop;

-- Semana 10: rutas publicas (no requieren rol)
INSERT INTO ruta (ruta, requiere_rol)
SELECT r.ruta, false
FROM (SELECT '/consultas/**' AS ruta
      UNION ALL SELECT '/acceso_denegado'
      UNION ALL SELECT '/error') r
WHERE NOT EXISTS (SELECT 1 FROM ruta x WHERE x.ruta = r.ruta);

-- Semana 13: asignacion de roles solo para ADMIN (id_rol = 1)
INSERT INTO ruta (ruta, id_rol)
SELECT '/usuario_rol/**', 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM ruta WHERE ruta = '/usuario_rol/**');

-- Para comprobarlo:
SELECT r.id_ruta, r.ruta, r.requiere_rol, ro.rol
FROM ruta r LEFT JOIN rol ro ON r.id_rol = ro.id_rol
ORDER BY r.requiere_rol, r.ruta;
