# Nova Store - Tienda virtual

Tienda virtual full-stack con la misma arquitectura de Cinerama:
Spring Boot 3 + Oracle 21c XE + JWT en el backend, Angular 18 standalone
con signals en el frontend.

## Funcionalidades

- Registro e inicio de sesión con JWT.
- Catálogo de productos con búsqueda, categorías, marcas, precio y orden.
- Carrito de compras con stock validado y envío gratis desde S/ 150.
- Checkout con dirección de envío y creación de pedido.
- Pasarela de pagos simulada con validación de tarjeta (Luhn).
- Seguimiento de pedidos por código, público.
- Mis pedidos: detalle, pago pendiente y cancelación.
- Panel administrativo: resumen, productos, categorías, pedidos y usuarios.

## Estructura

```
backend/    Spring Boot (entity -> dto -> repository -> service -> controller)
  db/       Scripts Oracle (esquema y DDL)
frontend/   Angular 18 (core/services, features, shared)
```

## Requisitos

- JDK 21 y Maven.
- Node 20 o superior.
- Oracle Database 21c XE en `localhost:1521/XE`.

## Base de datos

El backend crea el esquema con `ddl-auto: update`. Si el usuario no existe:

```
sqlplus / as sysdba @backend/db/00_crear_esquema.sql
sqlplus ecommerceBD/123@localhost:1521/XE @backend/db/01_ddl_tablas.sql
```

Credenciales por defecto: `ecommerceBD / 123`.
Se pueden cambiar con `DB_USERNAME` y `DB_PASSWORD`, o en `backend/.env`.

## Ejecutar

Terminal 1:

```
cd backend
mvn spring-boot:run
```

Terminal 2:

```
cd frontend
npm install
npm start
```

- Tienda: http://localhost:4200
- API: http://localhost:8083/ecommerce/api/v1
- Swagger: http://localhost:8083/ecommerce/swagger-ui/index.html

## Cuentas demo

| Rol     | Email            | Contraseña  |
|---------|------------------|-------------|
| Admin   | admin@nova.pe    | admin123    |
| Cliente | cliente@nova.pe  | cliente123  |

## Pago simulado

Usa cualquier tarjeta que pase Luhn. Ejemplo de prueba:
`4111 1111 1111 1111`, vence `12/30`, CVV `123`.
No se cobra dinero real; el pago queda como APROBADO y el pedido pasa a PAGADO.

## Configuración

Variables opcionales en `backend/.env`:

```
DB_USERNAME=ecommerceBD
DB_PASSWORD=123
SECURITY_JWT_SECRET_KEY=<clave Base64>
TIENDA_SEED=true
TIENDA_ADMIN_EMAIL=admin@nova.pe
TIENDA_ADMIN_PASSWORD=admin123
TIENDA_ENVIO_GRATIS=150
TIENDA_COSTO_ENVIO=12
```

Los datos demo se crean solo si las tablas están vacías.

