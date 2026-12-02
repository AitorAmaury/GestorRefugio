# Gestión de un refugio de animales con MongoDB

Proyecto del Tema 4 de Acceso a Datos (DAM). Aplicación de consola en Java que gestiona un refugio de animales: sus animales (con historial médico), los adoptantes y las adopciones (solicitudes, resolución y seguimiento). Los datos se guardan en MongoDB y se accede a ellos únicamente con el driver oficial de MongoDB para Java, sin ORM ni ODM.

Autor: Aitor

## Requisitos

- JDK 23
- MongoDB Community Server en local, puerto 27017 y sin autenticación
- IntelliJ IDEA (Maven integrado)
- MongoDB Compass (opcional, para consultar la base de datos)
- Dependencia: `mongodb-driver-sync` 5.2.1, que descarga Maven automáticamente

## Puesta en marcha

1. Clonar el repositorio: `git clone <url-del-repositorio>`
2. Comprobar que el servidor de MongoDB está arrancado en `localhost:27017`.
3. Abrir en IntelliJ la carpeta `Gestor_Refugio` (la que contiene el `pom.xml`), no la carpeta superior. La aplicación busca los datos iniciales en la ruta relativa `datos/`.
4. Esperar a que Maven descargue las dependencias.
5. Ejecutar la clase `Main`.

La base de datos se llama `refugio_animales`. Si sus colecciones están vacías, la aplicación carga automáticamente los datos iniciales de la carpeta `datos/` y crea los índices al arrancar. Si ya contienen datos, no los toca.

### Inicialización manual (alternativa)

El script `scripts/inicializar.js` borra las colecciones, las crea de nuevo con los mismos datos iniciales y crea los índices. Se puede ejecutar con `mongosh --file scripts/inicializar.js` o pegándolo en la consola de mongosh integrada en MongoDB Compass. Sirve también para devolver la base de datos a su estado inicial.

## Funcionalidades

- Menú principal con los datos del refugio (nombre, razón social, CIF, fecha de apertura, dirección y contacto) y modificación de los mismos.
- Gestión de animales: listado, ficha con historial médico, alta, modificación, baja y registros médicos.
- Gestión de adoptantes: listado, ficha (con preferencias, solicitudes y adopciones), alta, modificación y baja.
- Gestión de adopciones: listado, ficha con seguimiento, registro de solicitudes, resolución (aprobar o rechazar), seguimiento de las aprobadas y baja.
- Exportación de animales, adoptantes y adopciones a JSON y XML, en la carpeta `exportaciones/`.
- Metadatos de la base de datos: colecciones con su número de documentos, índices (nombre, campos y tipo) y exportación a JSON y XML.

## Estructura del proyecto

| Carpeta | Contenido |
| --- | --- |
| `src/main/java/conexion` | Conexión a MongoDB (Singleton) |
| `src/main/java/models` | Clases del modelo |
| `src/main/java/idao` y `dao` | Interfaces y clases de acceso a datos (patrón DAO) |
| `src/main/java/menu` | Menús de consola |
| `src/main/java/exportacion` | Exportadores a JSON y XML |
| `src/main/java/utils` | Validaciones, fechas y carga de datos iniciales |
| `datos` | Datos iniciales en JSON |
| `scripts` | Script de inicialización de MongoDB |
| `docs` | Memoria y actas de seguimiento |

## Diseño de la base de datos

| Colección | Clave `_id` | Datos embebidos | Referencias |
| --- | --- | --- | --- |
| `refugio` | 1 (documento único) | `direccion`, `contacto` | |
| `animales` | número entero | `historialMedico` (array) | |
| `adoptantes` | DNI/NIE | `preferencias` | |
| `adopciones` | número entero | `seguimiento` (array) | `idAnimal`, `dniAdoptante` |

Las bajas son lógicas (campo `eliminado`). Un animal o un adoptante con adopciones pendientes o aprobadas no se puede dar de baja, y una adopción aprobada no se puede dar de baja porque forma parte del histórico.