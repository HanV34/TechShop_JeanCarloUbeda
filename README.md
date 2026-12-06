# TechShop – SC-403 Desarrollo de Aplicaciones Web y Patrones

Tienda en línea desarrollada semana a semana durante el curso SC-403 (Universidad Fidélitas).

- **Estudiante:** Jean Carlo Ubeda Bonilla (HanV34)
- **Tablero Kanban del curso:** https://github.com/users/HanV34/projects/2/views/1

## Tecnologías

- Java 21, Spring Boot 4, Maven (NetBeans)
- Thymeleaf, Bootstrap 5 y Font Awesome (webjars)
- MySQL con Spring Data JPA / Hibernate
- Spring Security (usuarios, roles y rutas desde la base de datos)
- Cloudinary para las imágenes (en lugar de Firebase)
- Gmail SMTP para los correos de registro

## Contenido por semana

| Semana | Qué se hizo |
|---|---|
| 1 | Proyecto base Spring Boot, páginas HTML con multimedia e iframes, Dockerfile |
| 2 | Plantilla general con fragmentos, Bootstrap e internacionalización (es, en, fr, pt) |
| 3 y 4 | Conexión a MySQL y CRUD de Categoría |
| 4 | Subida de imágenes a Cloudinary |
| 5 | CRUD de Producto |
| 6 | Relación Categoría–Producto y catálogo por categoría |
| 8 | Consultas derivadas, JPQL y SQL nativo; Tarea 2 (búsqueda por descripción) |
| 9 | Spring Security: login, logout y permisos por rol |
| 10 | Usuarios, roles y rutas leídos de la base de datos |
| 11 | CRUD de usuarios y registro con correo de activación |
| 12 | Carrito de compras y factura |
| 13 | Mantenimiento de constantes y asignación de roles |

(No hubo semana 7 en el curso).

## Cómo ejecutarlo

1. En MySQL Workbench (con `root`) ejecutar `creaTablas.sql` de este repositorio. Crea la base `techshop`, el usuario de conexión y los datos de prueba. Ojo: si la base ya existe, la borra y la vuelve a crear.
2. Crear `src/main/resources/application-local.properties` (no se sube al repositorio) con:
   ```
   cloudinary.cloud-name=...
   cloudinary.api-key=...
   cloudinary.api-secret=...
   spring.mail.username=...@gmail.com
   spring.mail.password=clave de aplicación de 16 letras
   ```
3. En NetBeans: *Clean and Build* y *Run File* sobre `TiendaApplication.java`.
4. Abrir http://localhost

Usuarios de prueba: `juan`/`123` (ADMIN), `rebeca`/`456` (VENDEDOR), `pedro`/`789` (USER).
