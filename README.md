# Limonada — Agenda médica con lista de espera

Proyecto Java Swing + Maven + MySQL, organizado por capas MVC. La lista de espera es FIFO independiente por médico. Al cancelar una cita, se reasigna el mismo registro de `appointment` al primer paciente elegible en una sola transacción; si nadie espera, solo se elimina la cita.

## Requisitos
- JDK 17 o superior
- Apache NetBeans con soporte Maven
- MySQL 8.x y la base `limonada` creada con el SQL proporcionado

## Configurar conexión
La aplicación no contiene credenciales. Define estas variables de entorno antes de iniciar NetBeans (o en la configuración de ejecución):

| Variable | Ejemplo local |
|---|---|
| `LIMONADA_DB_URL` | `jdbc:mysql://localhost:3306/limonada?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true` |
| `LIMONADA_DB_USER` | `root` |
| `LIMONADA_DB_PASSWORD` | contraseña de MySQL |

Si no defines variables, usa localhost:3306/limonada, usuario `root` y contraseña vacía. Para Railway usa la URL JDBC de tu instancia y credenciales en las variables, nunca las subas a GitHub.

## Abrir en NetBeans
1. Extrae la carpeta `Limonada` del ZIP.
2. En NetBeans: **File > Open Project** y selecciona la carpeta que contiene `pom.xml`.
3. Configura las tres variables de entorno y verifica que MySQL esté encendido.
4. Ejecuta el proyecto (Run Project) o `mvn clean compile exec:java`.

## Demostración de la lista de espera
El SQL que compartiste crea dos pacientes en espera para Dr. Pérez. La cita de demostración está asignada inicialmente a Beto Primero para mañana a las 09:30. En la pantalla principal pulsa **Cancelar Cita**: el sistema informa cuántos esperan, pide confirmación y asigna el mismo horario a Carla Segunda (FIFO). Al cancelar nuevamente, Eva Tercera recibe el horario. El motivo de consulta no se copia al nuevo paciente.

En el menú **Lista de espera** puedes consultar la fila, agregar pacientes y quitar una entrada (baja lógica `CANCELLED`). Atajo **Ctrl+L** para consultar.

## Arquitectura
- `view`: `Main` y `WaitListView` (Swing)
- `controller`: reglas y SQL parametrizado
- `model`: entidades y resultados
- `db`: `ConnectionProvider` y `DbConnection` Singleton que abre conexiones independientes

La aplicación no implementa login/roles/cifrado de datos; esas medidas aparecen como propuesta en el documento académico, no como funcionalidad actual.
