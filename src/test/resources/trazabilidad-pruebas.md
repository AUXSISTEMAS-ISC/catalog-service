# Trazabilidad de pruebas

## Tipos de pruebas aplicables

- **Unitarias de servicio:** verifican reglas CRUD y conversiones a DTO con repositorios simulados. No requieren MySQL y no comparten estado.
- **De capa web:** usan `@WebMvcTest` y `MockMvc` para comprobar rutas, códigos HTTP, validación Jakarta y el formato de errores. Los servicios se sustituyen por mocks, por lo que tampoco se conecta a una base de datos.
- **Integración de persistencia:** es el siguiente nivel recomendado para validar mapeos y consultas contra MySQL. No se incluye en esta suite; puede incorporarse con una instancia MySQL desechable de Testcontainers para mantener paridad con producción sin tocar datos reales.

La aplicación usa Java 25, Spring Boot 3.5.16 y MySQL. La conexión se configura con `DB_URL`, `DB_USERNAME` y `DB_PASSWORD`. Las pruebas actuales reproducen la capa correspondiente, pero aíslan la base de datos mediante mocks; ninguna prueba accede a la base configurada para la aplicación.

## Casos y trazabilidad

| Requisito | Cobertura |
| --- | --- |
| CRUD y conversión de productos | `ProductoServicioTest`: listar, buscar, crear, actualizar y eliminar |
| Reglas de producto y registros ausentes | `ProductoServicioTest`: categoría inexistente y producto inexistente en búsqueda, actualización y eliminación |
| CRUD y conversión de categorías | `CategoriaServicioTest`: listar, buscar, crear, actualizar y eliminar |
| Registros de categoría ausentes | `CategoriaServicioTest`: búsqueda, actualización y eliminación de una categoría inexistente |
| Contrato REST y códigos HTTP | `ControladoresCatalogoTest`: consulta, creación (201), actualización (200) y eliminación (204) |
| Validación de solicitudes | `ControladoresCatalogoTest`: producto y categoría inválidos devuelven 400 |
| Errores de recurso | `ControladoresCatalogoTest`: producto y categoría inexistentes devuelven 404 con `ErrorRespuestaDTO` |

## Ejecución

Desde la raíz del proyecto:

```powershell
.\apache-maven-3.9.6\bin\mvn.cmd test
```

Para ejecutar solo las pruebas de servicio y web:

```powershell
.\apache-maven-3.9.6\bin\mvn.cmd -Dtest=ProductoServicioTest,CategoriaServicioTest,ControladoresCatalogoTest test
```
