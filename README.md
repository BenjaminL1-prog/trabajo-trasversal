# Biblioteca Escolar

Aplicación de escritorio desarrollada a partir de un proyecto académico de
Analista Programador (Duoc UC, Chile). Gestiona el catálogo de una biblioteca
escolar ficticia, sus estudiantes y la circulación de ejemplares.

**Java 21 · Swing · JDBC · MySQL 8.0+ · Maven · JUnit 5**

## Funcionalidades

- Inicio de sesión por identificador y contraseña, con paneles distintos
  para bibliotecarios y estudiantes.
- El bibliotecario registra, consulta, modifica y elimina libros, categorías
  y estudiantes. Las claves foráneas protegen las referencias existentes.
- Registro de préstamos con comprobación de stock y devolución con
  recuperación de existencias, en transacciones JDBC. Los bloqueos de fila
  evitan prestar el último ejemplar dos veces y devolver un mismo préstamo
  varias veces.
- El estudiante consulta el catálogo y las existencias disponibles.
- Contraseñas de usuarios derivadas mediante PBKDF2-HMAC-SHA256 con sal
  aleatoria y 600.000 iteraciones. Conexión a MySQL por variables de entorno.

## Estructura

```text
src/main/java/
  conexion/   conexión JDBC independiente por operación
  dao/        consultas parametrizadas y transacciones
  modelo/     entidades del dominio
  seguridad/  hash y herramienta administrativa de cuentas
  vista/      ventanas Swing
  Main.java   punto de entrada
src/test/java/  pruebas unitarias y de integración
database/       esquema y datos ficticios
```

Relaciones: una categoría tiene varios libros; cada préstamo pertenece a un
estudiante y un libro. Las cuentas de acceso son independientes del registro
de estudiantes en esta versión.

## Ejecutar

Requisitos: JDK 21, Maven 3.9+, MySQL 8.0+ (preferiblemente 8.4), entorno gráfico.
Utiliza una base **nueva y aislada de desarrollo**; no hay migración de una
base anterior. En particular, la tabla usuarios requiere la columna
`password_hash`, no una columna con contraseñas en texto plano.
Respalda cualquier base existente y prepara una migración revisada antes de
intentar reutilizar datos.

```sh
git clone https://github.com/BenjaminL1-prog/trabajo-trasversal.git
cd trabajo-trasversal
# Mientras la PR esté en revisión:
git switch portfolio/foundation
mysql -u root -p
```

En el cliente MySQL, desde la raíz del repositorio:

```sql
SOURCE database/schema.sql;
-- Opcional: tres registros ficticios, sin usuarios ni contraseñas.
SOURCE database/demo.sql;

CREATE USER 'biblioteca_app'@'localhost' IDENTIFIED BY RANDOM PASSWORD;
GRANT SELECT ON biblioteca_escolar.usuarios TO 'biblioteca_app'@'localhost';
GRANT SELECT, INSERT, UPDATE, DELETE ON biblioteca_escolar.categorias TO 'biblioteca_app'@'localhost';
GRANT SELECT, INSERT, UPDATE, DELETE ON biblioteca_escolar.estudiantes TO 'biblioteca_app'@'localhost';
GRANT SELECT, INSERT, UPDATE, DELETE ON biblioteca_escolar.libros TO 'biblioteca_app'@'localhost';
GRANT SELECT, INSERT, UPDATE ON biblioteca_escolar.prestamos TO 'biblioteca_app'@'localhost';
```

La contraseña generada es privada. Si ya existe la cuenta, reutilízala o
crea otra. Para crear usuarios del sistema se necesita una cuenta MySQL
administrativa con permiso INSERT en la tabla usuarios. Configura temporalmente
sus credenciales en el entorno y ejecuta:

```sh
mvn compile exec:java -Dapp.mainClass=seguridad.CrearUsuario
```

La herramienta pide nombre, identificador, correo, rol y contraseña en una
terminal interactiva. Para una demo, puedes crear identificadores deliberadamente
ficticios como DEMO-BIB y DEMO-EST; no hay datos de personas reales ni una
contraseña predeterminada. Después cambia las variables al usuario
`biblioteca_app` antes de arrancar la aplicación. No se requiere acceso
administrativo durante el uso normal.

Variables de entorno:

| Variable | Uso |
| --- | --- |
| BIBLIOTECA_DB_URL | Por defecto `jdbc:mysql://localhost:3306/biblioteca_escolar` |
| BIBLIOTECA_DB_USER | Usuario MySQL, obligatorio |
| BIBLIOTECA_DB_PASSWORD | Contraseña MySQL, obligatoria |

Ejemplo en PowerShell (reemplaza el usuario al aprovisionar cuentas):

```powershell
$env:BIBLIOTECA_DB_USER = "biblioteca_app"
$env:BIBLIOTECA_DB_PASSWORD = [System.Net.NetworkCredential]::new("", (Read-Host "Contraseña MySQL" -AsSecureString)).Password
$env:BIBLIOTECA_DB_URL = "jdbc:mysql://localhost:3306/biblioteca_escolar"
mvn clean verify
mvn exec:java
```

Bash:

```bash
export BIBLIOTECA_DB_USER=biblioteca_app
read -rs -p "Contraseña MySQL: " BIBLIOTECA_DB_PASSWORD; echo
export BIBLIOTECA_DB_PASSWORD
mvn clean verify
mvn exec:java
```

En IntelliJ, importa el pom.xml y configura las variables en Run Configuration.
El archivo .env.example es una referencia, no se carga automáticamente.

## Pruebas

`mvn test` ejecuta JUnit sin MySQL: configuración y derivación/verificación
de contraseñas. GitHub Actions también ejecuta pruebas con MySQL 8.4 aislado
para verificar CRUD, relaciones, autenticación, préstamos, devoluciones,
stock y operaciones concurrentes. Si dispones de una base **desechable** con
el esquema preparado y credenciales de prueba con permisos de escritura,
puedes ejecutar:

```powershell
$env:BIBLIOTECA_INTEGRATION_TEST = "true"
mvn -Pintegration verify
```

No ejecutes las pruebas de integración sobre una base real.

## Límites

- Aplicación de escritorio educativa, no un sistema preparado para producción.
  Los roles controlan las ventanas disponibles; la conexión compartida a
  MySQL no impone autorización por cada usuario de la aplicación.
- No hay recuperación de contraseñas, gestión de sesiones centralizada ni
  protección contra intentos reiterados de inicio de sesión.
- El stock representa ejemplares disponibles, no inventario total. Las
  ediciones comprueban el stock mostrado originalmente para no sobrescribir
  cambios de préstamos o devoluciones.
- Las consultas se ejecutan de forma sincrónica en las ventanas. Falta la
  validación visual en un equipo con entorno gráfico.
- El ZIP académico no forma parte del nuevo árbol de código; queda en el
  historial y en la rama original mientras la PR esté en revisión. No
  contiene una migración de las contraseñas anteriores.

Referencia técnica de seguridad: [OWASP Password Storage Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html).

## Autor

Benjamín Lizama — estudiante de Analista Programador, Duoc UC, Chile.
[GitHub](https://github.com/BenjaminL1-prog)
