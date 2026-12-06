-- Semana 13: la pantalla de asignar roles usa /usuario_rol/**, pero en el creaTablas.sql
-- la ruta quedó escrita como '/usuario_role/**'. Sin esto, cualquier usuario que haya
-- iniciado sesión (aunque no sea ADMIN) podría entrar a quitar o dar roles.
-- Se puede correr más de una vez.
USE techshop;

INSERT INTO ruta (ruta, id_rol)
SELECT '/usuario_rol/**', 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM ruta WHERE ruta = '/usuario_rol/**');

-- Para comprobarlo:
SELECT r.id_ruta, r.ruta, r.requiere_rol, ro.rol
FROM ruta r LEFT JOIN rol ro ON r.id_rol = ro.id_rol
WHERE r.ruta LIKE '/usuario%' OR r.ruta LIKE '/constante%';
