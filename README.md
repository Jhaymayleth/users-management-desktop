# Users Management Desktop

Aplicación Java 17 de escritorio que aplica arquitectura hexagonal y conceptos de DDD al CRUDL de
usuarios y al catálogo de productos del **CEA Ejercicio 28 — Lavadero**.

## Alcance del catálogo

`ProductModel` representa el agregado Producto. Sus Value Objects validan los datos y el agregado
mantiene la coherencia entre precios, inventario y estado. En la Unidad 2, el catálogo se persiste
en memoria. Para la Unidad 3 también está implementado un adaptador PostgreSQL con JDBC; el modo
predeterminado sigue siendo memoria. La gestión existente de usuarios conserva su adaptador MySQL.

## Arquitectura

- **Dominio:** `ProductModel`, Value Objects, estado y excepciones de negocio.
- **Aplicación:** casos de uso que orquestan validación y puertos de salida.
- **Infraestructura:** controlador y handlers CLI, adaptadores de productos en memoria/PostgreSQL
  y adaptador MySQL de usuarios.
- **Configuración:** `DependencyContainer` conecta las capas sin que el dominio conozca la CLI ni
  las bases de datos.

Consulta el [diagrama y las reglas del producto](docs/product-architecture.md) y el
[lenguaje ubicuo](docs/lenguaje-ubicuo-producto.md).

## Ejecución y pruebas

Requisitos: JDK 17 y Maven.

```powershell
mvn test
mvn verify
```

Para iniciar la aplicación, ejecuta `com.jcaa.usersmanagement.Main` desde el IDE. La aplicación
requiere una conexión MySQL válida para el adaptador existente de usuarios.

## Configuración local

`src/main/resources/application.properties` contiene valores de ejemplo. Para credenciales locales,
crea `src/main/resources/application-local.properties`; sus claves sobrescriben las del archivo de
ejemplo. Ese archivo está ignorado por Git: no añadas contraseñas ni tokens a archivos versionados.
La [configuración de PostgreSQL para Producto](docs/database/README.md) explica cómo preparar la
base local y activar el adaptador.

## Unidad 4 — Consultas, reportes y notificaciones

Se amplía la aplicación de consola sin cambiar su arquitectura hexagonal: se agregaron cinco
consultas del CEA, exportación de resultados y notificación por correo. Todo se ejecuta desde el
mismo menú; no se incorporan entrypoints REST.

### Consultas implementadas

| # | Enunciado original (CEA) | Filtros | Resultado esperado con los datos de prueba |
|---|---|---|---|
| 3 | Catálogo detallado de productos y servicios disponibles | Ninguno | Productos y servicios en estado `disponible`, con su categoría (cruce `producto`/`servicio` ↔ `categoría`) |
| 5 | Listar todos los productos con marca, precio de compra y stock | Marca (texto, `ILIKE`) | Champú/Aceite/Silicona con marca Simoniz o Mobil, precio de compra y stock |
| 6 | Mostrar los productos que están por agotarse | Umbral de stock (entero) | Silicona tablero premium (stock 2) al usar umbral 5 |
| 7 | Consultar los proveedores de los productos que están por agotarse | Umbral de stock (entero) | Productos con stock bajo y sus proveedores (Distribuidora Química SAS, Lubricantes del Caribe) |
| 16 | Listar los productos con su nuevo precio de venta | Ninguno | Precio de venta recalculado, conteo de proveedores y suma de compras por producto (agregación) |

Las sentencias usan SQL + JDBC con `PreparedStatement` para todos los valores del usuario, sin ORM.
El adaptador `CeaQueryJdbcAdapter` implementa el puerto de salida `CeaQueryPort`.

### Exportación y notificación

- Patrón **Strategy**: contrato `ReportExporter` y un exportador por formato (`JsonReportExporter`,
  `ExcelReportExporter`, `PdfReportExporter`). `ExportReportService` selecciona la estrategia.
- Los archivos se guardan en la carpeta `reports/` del proyecto.
- La notificación reutiliza `EmailSenderPort` y `JavaMailEmailSenderAdapter` (SMTP/Brevo) e incluye
  nombre de la consulta, fecha, formato y cantidad de registros. Nunca incluye contraseñas.

### Modelo relacional, DER y scripts

El DER está en [`docs/der-lavadero.png`](docs/der-lavadero.png) y el modelo relacional completo en
[`docs/modelo-relacional.md`](docs/modelo-relacional.md) (24 tablas y 36 llaves foráneas).
Los scripts DDL/DML correspondientes están en `db/supabase/ddl-dml.sql`; ese mismo archivo se
ejecuta en Supabase antes de iniciar la aplicación y coincide con ambos modelos.

### Configuración para el docente

1. Copiar `src/main/resources/application-local.properties.example` como
   `src/main/resources/application-local.properties` (este último está ignorado por Git).
2. Completar `supabase.db.*` con los datos del proyecto Supabase y `smtp.*` con un servidor SMTP
   (por ejemplo Brevo). Configurar `report.notification.email` con la cuenta de prueba.
3. Ejecutar `db/supabase/ddl-dml.sql` en el editor SQL de Supabase.
4. `mvn test` y `mvn verify`. Luego ejecutar `com.jcaa.usersmanagement.Main` y elegir la opción
   `[13] CEA queries, export and notify`.

Si la base remota no responde, la consola informa el fallo y vuelve al menú. Si falla el correo, se
muestra por separado el resultado de la exportación y el estado de la notificación; el archivo
generado se conserva.
