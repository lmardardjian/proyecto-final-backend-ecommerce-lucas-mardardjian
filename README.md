# Librería Constantinopla — API REST

API REST de un e-commerce de libros (clásicos y sagas juveniles), hecha con **Spring Boot** y **MySQL** como proyecto final del curso de Java Back-End de TechLab.

Gestiona productos, categorías, usuarios y pedidos: valida y descuenta stock, calcula totales, maneja los estados de cada pedido y guarda el historial de cada usuario. Se integra con un frontend en HTML, Bootstrap y JavaScript.

- **Frontend:** https://github.com/lmardardjian/libreria-constantinopla-front
- **Decisiones del proyecto:** [docs/decisiones.md](docs/decisiones.md)

## Tecnologías

- Java 21
- Spring Boot 4 (Spring Web MVC, Spring Data JPA, Bean Validation)
- Hibernate (JPA)
- MySQL 8
- Maven (incluye el wrapper `mvnw`, no hace falta instalar Maven)

## Cómo ejecutarlo

### 1. Crear la base de datos

Con MySQL corriendo, en MySQL Workbench o en la consola de MySQL:

```sql
CREATE DATABASE techlabdb;
```

Las tablas no hace falta crearlas: Hibernate las crea al arrancar (`spring.jpa.hibernate.ddl-auto=update`).

### 2. Configurar la contraseña de MySQL

La conexión está en `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/techlabdb
spring.datasource.username=root
spring.datasource.password=${DB_PASSWORD}
```

La contraseña **no está en el repositorio**: se lee de la variable de entorno `DB_PASSWORD`. En Windows se crea una sola vez con:

```powershell
setx DB_PASSWORD "tu-contraseña-de-mysql"
```

Después hay que **abrir una terminal nueva** para que la variable esté disponible. (En Linux o macOS: `export DB_PASSWORD="..."`.)

Si tu usuario de MySQL no es `root` o la base está en otro puerto, cambiá esas líneas de `application.properties`.

### 3. Arrancar la API

Desde la carpeta del proyecto:

```powershell
.\mvnw.cmd spring-boot:run
```

(En Linux o macOS: `./mvnw spring-boot:run`.)

La API queda en **http://localhost:8080/api**. Para comprobarlo, abrí http://localhost:8080/api/productos en el navegador.

### Datos iniciales

Al arrancar con la base vacía, la API carga datos de ejemplo (clase `DatosIniciales`):

- El **usuario 1**, que es el que usa el front para hacer los pedidos (todavía no hay login).
- 4 categorías: Clásicos, Fantasía, Distopía y Deportes.
- 19 libros, con la URL de su tapa en Open Library (salvo *Gol 1*, que no tiene). *Alicia en el país de las maravillas* tiene stock 0 y *Harry Potter y las reliquias de la Muerte* stock 2, para poder probar los casos sin stock.

Si la base ya tiene datos, no carga nada.

### Usar el frontend

1. Arrancá la API.
2. Abrí el repositorio del front con **Live Server** de VS Code (puerto 5500) o desde GitHub Pages.

La API tiene CORS habilitado para `http://localhost:5500`, `http://127.0.0.1:5500` y `https://lmardardjian.github.io`.

## Endpoints

Todas las rutas empiezan con `/api`. Los cuerpos y las respuestas son JSON.

### Productos

| Método | Ruta | Qué hace | Respuestas |
|---|---|---|---|
| GET | `/api/productos` | Lista todos los productos | 200 |
| GET | `/api/productos/{id}` | Detalle de un producto | 200, 404 |
| GET | `/api/productos/buscar?nombre=potter` | Busca por nombre (contiene el texto, sin importar mayúsculas) | 200 |
| POST | `/api/productos` | Crea un producto | 201, 400, 404 (categoría inexistente) |
| PUT | `/api/productos/{id}` | Actualiza un producto | 200, 400, 404 |
| DELETE | `/api/productos/{id}` | Elimina un producto | 204, 404, 400 (si figura en pedidos) |

Cuerpo para crear o actualizar:

```json
{
  "nombre": "Harry Potter y la piedra filosofal",
  "descripcion": "J. K. Rowling. Harry descubre que es mago y entra a Hogwarts.",
  "precio": 22000,
  "categoriaId": 2,
  "imagenUrl": "",
  "stock": 20
}
```

Validaciones: nombre obligatorio, precio mayor a 0, stock no negativo, categoría obligatoria y existente, descripción opcional (hasta 1000 caracteres). La respuesta trae la categoría como objeto: `"categoria": {"id": 2, "nombre": "Fantasía"}`.

### Categorías

| Método | Ruta | Qué hace | Respuestas |
|---|---|---|---|
| GET | `/api/categorias` | Lista las categorías | 200 |
| GET | `/api/categorias/{id}` | Detalle de una categoría | 200, 404 |
| POST | `/api/categorias` | Crea una categoría: `{"nombre": "Policiales"}` | 201, 400 (vacía o repetida) |
| PUT | `/api/categorias/{id}` | Renombra una categoría | 200, 400, 404 |
| DELETE | `/api/categorias/{id}` | Elimina una categoría | 204, 404, 400 (si tiene productos) |

### Usuarios

| Método | Ruta | Qué hace | Respuestas |
|---|---|---|---|
| GET | `/api/usuarios` | Lista los usuarios | 200 |
| GET | `/api/usuarios/{id}` | Detalle de un usuario | 200, 404 |
| POST | `/api/usuarios` | Crea un usuario: `{"nombre": "Ana", "email": "ana@mail.com"}` | 201, 400 (datos inválidos o email repetido) |
| GET | `/api/usuarios/{id}/pedidos` | Historial de pedidos del usuario, del más nuevo al más viejo | 200, 404 |

### Pedidos

| Método | Ruta | Qué hace | Respuestas |
|---|---|---|---|
| POST | `/api/pedidos` | Crea un pedido | 201, 400 (stock insuficiente o datos inválidos), 404 (usuario o producto inexistente) |
| GET | `/api/pedidos` | Lista todos los pedidos | 200 |
| GET | `/api/pedidos/{id}` | Detalle de un pedido | 200, 404 |
| PATCH | `/api/pedidos/{id}/estado` | Cambia el estado: `{"estado": "enviado"}` | 200, 400, 404 |

Cuerpo para crear un pedido:

```json
{
  "usuarioId": 1,
  "itemsPedido": [
    { "productoId": 7, "cantidad": 2 },
    { "productoId": 3, "cantidad": 1 }
  ]
}
```

Al crear un pedido, la API:

1. Valida que haya stock de cada producto. Si no alcanza, responde **400** con `StockInsuficienteException`, por ejemplo *"Stock insuficiente para "Emma": pediste 5 y hay 3."*
2. Guarda en cada línea el precio del momento, calcula el total y descuenta el stock.
3. Deja el pedido en estado **pendiente**.

Todo ocurre en una transacción (`@Transactional`): si una línea falla, no se descuenta stock de ninguna.

**Estados:** pendiente, confirmado, enviado, entregado y cancelado. Entregado y cancelado son finales: después no se puede cambiar el estado. Cancelar un pedido devuelve el stock.

### Errores

Todos los errores pasan por el manejador global (`@RestControllerAdvice`) y tienen el mismo formato:

```json
{ "codigo": 404, "mensaje": "No existe un producto con ID 999.", "fecha": "2026-12-03T18:47:07" }
```

| Código | Cuándo |
|---|---|
| 400 | Datos inválidos, JSON mal escrito, ID que no es un número, stock insuficiente, estado inexistente, borrar algo que está en uso |
| 404 | Producto, categoría, usuario, pedido o ruta inexistente |
| 405 | Método HTTP no permitido en esa ruta |
| 500 | Error inesperado (sin detalles internos) |

## Probar con Postman

En [docs/postman](docs/postman) está la colección **libreria-constantinopla.postman_collection.json** con 49 peticiones: el CRUD completo, pedidos, cambios de estado y todos los casos de error. Cada nombre termina con el código esperado.

1. En Postman: *Import → File* y elegí el archivo.
2. Con la API corriendo, usá *Run collection* para ejecutarla en orden. Las peticiones "Crear ..." guardan el ID creado en variables que usan las siguientes.

## Estructura del proyecto

Capas dentro de cada tema: así se cumplen los paquetes que pide la consigna (`productos`, `pedidos`, `excepciones`) y las capas que pide el checklist (`controller`, `service`, `repository`, `model`).

```
src/main/java/com/techlab
├── EcommerceApplication.java      Clase principal
├── productos
│   ├── controller   ProductoController, CategoriaController
│   ├── service      ProductoService, CategoriaService
│   ├── repository   ProductoRepository, CategoriaRepository
│   └── model        Producto, Categoria
├── pedidos
│   ├── controller   PedidoController
│   ├── service      PedidoService
│   ├── repository   PedidoRepository, LineaPedidoRepository
│   └── model        Pedido, LineaPedido, EstadoPedido y los JSON de entrada
├── usuarios
│   ├── controller   UsuarioController (incluye el historial de pedidos)
│   ├── service      UsuarioService
│   ├── repository   UsuarioRepository
│   └── model        Usuario
├── excepciones      Excepciones propias, ErrorRespuesta y ManejadorGlobalExcepciones
└── configuracion    CorsConfig y DatosIniciales
```

### Modelo de datos

- **Producto** pertenece a una **Categoria** (muchos a uno).
- **Pedido** pertenece a un **Usuario** y tiene muchas **LineaPedido** (uno a muchos).
- Cada **LineaPedido** apunta a un **Producto** y guarda cantidad y precio unitario.

## Autor

Lucas Mardardjian — Curso de Java Back-End, TechLab.
