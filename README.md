# Sistema Antaqa Cafe

Sistema de gestion para cafeteria con backend Spring Boot, frontend Angular y base de datos MySQL.

## Requisitos

- Java 21
- Maven 3.9+
- Node.js 22+
- npm 10+
- MySQL 8.0.16 o superior

## 1. Crear la base de datos

Abre MySQL Workbench o tu cliente MySQL y ejecuta el script completo:

```sql
antaqa_cafe_mysql_sin_procedimientos.sql
```

El script crea la base de datos `antaqa_cafe`, tablas, relaciones, restricciones y datos iniciales.

Si ya habias creado la base antes de agregar perfiles con foto, ejecuta:

```sql
ALTER TABLE usuario ADD COLUMN foto_url VARCHAR(500) NULL AFTER password_hash;
```

Credenciales iniciales:

| Rol | Usuario | Contrasena |
| --- | --- | --- |
| Administrador | `admin` | `admin123` |
| Mesero | `mesero` | `mesero123` |
| Cocina | `cocina` | `cocina123` |
| Cajero | `cajero` | `cajero123` |

## 2. Configurar el backend

Revisa la conexion MySQL en:

```text
backend/src/main/resources/application.properties
```

Valores por defecto:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/antaqa_cafe?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=root
```

Cambia `username` y `password` si tu MySQL usa otras credenciales.

## 3. Levantar el backend

Desde la carpeta `backend`:

```bash
mvn spring-boot:run
```

El backend queda en:

```text
http://localhost:8080
```

API principal:

```text
http://localhost:8080/api
```

WebSocket:

```text
http://localhost:8080/ws-antaqa
```

## 4. Levantar el frontend

Desde la carpeta `frontend`, instala dependencias:

```bash
npm install
```

Luego inicia Angular:

```bash
npm start
```

El frontend queda en:

```text
http://localhost:4200
```

## 5. Orden correcto de ejecucion

1. Ejecutar el script SQL en MySQL.
2. Verificar credenciales de MySQL en `application.properties`.
3. Levantar backend con `mvn spring-boot:run`.
4. Levantar frontend con `npm start`.
5. Entrar a `http://localhost:4200`.

## Modulos principales

Administrador:
- `Resumen`: indicadores de ventas, mesas activas y comandas pendientes.
- `Personal`: gestion de usuarios y roles.
- `Mesas`: gestion de mesas del local.
- `Productos`: categorias y carta de productos.
- `Reportes`: detalle de ventas y comprobantes.

Mesero:
- `Atenciones`: apertura de mesas, carrito y envio a cocina.
- `Mi historial`: atenciones pendientes de cobro y atenciones cobradas/finalizadas.

Cocina:
- `Comandas`: flujo pendiente, aceptada, preparacion y lista.
- `Completadas`: comandas listas o entregadas por cocina.

Cajero:
- `Cobros`: turno, pagos y comprobantes.
- `Mis cobros`: pagos registrados por el cajero.

## Verificaciones utiles

Compilar backend:

```bash
cd backend
mvn test
```

Compilar frontend:

```bash
cd frontend
npm run build
```

## Notas

- Los precios de productos incluyen IGV.
- La boleta permite DNI opcional.
- La factura requiere RUC de 11 digitos y razon social.
- Los cambios de comandas, pedidos y cobros se propagan en tiempo real mediante WebSocket.

## Solucion de problemas

### Error `Uncaught ReferenceError: global is not defined`

El frontend ya incluye `src/polyfills.ts` para definir `global` en navegador, requerido por `sockjs-client`.

Si el error aparece despues de actualizar el codigo:

1. Deten `npm start`.
2. Inicia nuevamente:

```bash
cd frontend
npm start
```

3. En el navegador, fuerza recarga con `Ctrl + F5`.
