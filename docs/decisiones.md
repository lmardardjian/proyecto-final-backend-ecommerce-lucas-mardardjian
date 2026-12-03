# Decisiones del proyecto (T1)

Notas para el README y la presentación.

## 1. Frontend

- Se usa el **template del curso** (https://github.com/emilianospinoso/proyecto-final-ecommerce), personalizado.
- Repo del front: https://github.com/lmardardjian/libreria-constantinopla-front
- **Temática:** librería de clásicos y sagas juveniles.
- **Nombre:** Librería Constantinopla.
- **Paleta:**

  | Color | Uso |
  |---|---|
  | `#78000C` bordó | Principal: header, footer, títulos y botones |
  | `#3457D5` azul | Secundario: links |
  | `#FFD700` dorado | Acento: contador del carrito y bordes decorativos |
  | `#FDFBD4` crema | Fondo |
  | `#2B2B2B` gris oscuro | Texto común (el dorado sobre crema no se lee) |

- **Tipografías:** Cinzel (títulos) y Lato (texto), de Google Fonts.
- **Imágenes:** en la base se guarda solo la URL (`imagenUrl`). Los libros de ejemplo usan tapas
  de Open Library (`covers.openlibrary.org`), elegidas de ediciones en español cuando las hay.
  *Gol 1* no tiene tapa en español ahí, así que queda vacío. Si un libro no tiene imagen o el link
  no carga, el front muestra su propia imagen "Sin tapa". Desde Administración se puede cambiar la URL.

## 2. Paquetes: capas dentro de cada tema

```
com.techlab
├── productos   (controller, service, repository, model)  Producto, Categoria
├── pedidos     (controller, service, repository, model)  Pedido, LineaPedido, EstadoPedido
├── usuarios    (controller, service, repository, model)  Usuario
├── excepciones  excepciones propias y manejador global
└── configuracion  CORS y carga de datos iniciales
```

**Por qué:** la consigna pide los paquetes `com.techlab.productos`, `com.techlab.pedidos` y
`com.techlab.excepciones`, y el checklist pide las capas `controller`, `service`, `repository`
y `model`. Poniendo las capas dentro de cada tema se cumplen las dos cosas sin forzar ninguna,
y todo lo de un mismo tema queda junto.

**Consecuencia:** hay imports entre temas (por ejemplo, `PedidoService` usa
`ProductoService` y `UsuarioService`, y el historial `GET /api/usuarios/{id}/pedidos` está en
`UsuarioController` pero lo resuelve `PedidoService`).

`configuracion` no es un tema del negocio: agrupa la configuración de CORS y la clase que carga
los datos de ejemplo al arrancar.

## 3. Alcance

- **Se hace:** CRUD de productos, categorías, usuarios mínimos (sin login), pedidos con líneas,
  validación y descuento de stock, estados del pedido, historial por usuario e integración con el front.
- **Opcional, solo si sobra tiempo:** alertas de stock mínimo, administración de usuarios,
  herencia de Producto y Swagger. Se sumó un opcional chico: cancelar un pedido devuelve el stock.

## Otros acuerdos

- Las rutas llevan el prefijo **`/api`**, como en la consigna (`GET /api/productos`).
- Los JSON usan los nombres de campo de la consigna: `nombre`, `descripcion`, `precio`,
  `categoriaId`, `imagenUrl`, `stock`; para pedidos, `usuarioId` e `itemsPedido` (`productoId`, `cantidad`).
- `descripcion` puede venir vacía.
- Los errores devuelven un JSON con el campo `mensaje` (el front lo muestra al usuario).
- Hasta que exista login, el front hace los pedidos con el usuario de **ID 1**, que la API crea
  al arrancar (`DatosIniciales`).
- Los IDs y las cantidades son `int` y los precios `double`, como pide la consigna (los IDs se
  declaran `Integer` porque un objeto que todavía no se guardó no tiene ID).
- Los nombres de producto se guardan como se escriben (se quitó `formatearNombreProducto` de la
  preentrega, que rompía títulos como "Gol 1: ¡Nace un gran equipo!").
- La contraseña de MySQL no se sube: `application.properties` la lee de la variable de entorno `DB_PASSWORD`.
