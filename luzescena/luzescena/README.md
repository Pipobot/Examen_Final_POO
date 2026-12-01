# LuzEscena

Aplicación de escritorio (JavaFX) para gestionar las solicitudes de un servicio de iluminación para eventos.
Reemplaza las planillas que provocaban códigos duplicados y errores de cobro, y guarda los datos en MySQL.

> Proyecto de la Evaluación Final Transversal de **DSY1102 - Programación Orientada a Objetos**.
> Integrantes: _Nombre 1_ y _Nombre 2_ · Sección: _XX_ · Variantes asignadas: **R1** e **I2**.

## Qué hace

- Registra solicitudes de dos tipos: **FocoLED** y **Proyector**, asociadas a un **Organizador** (existente o nuevo).
- Calcula el valor de cada solicitud en pesos chilenos de forma polimórfica.
- Lista las solicitudes en una tabla, con búsqueda en tiempo real por código o nombre del organizador.
- Permite editar (con el código bloqueado) y eliminar con confirmación.
- **R1:** el estado solo avanza Pendiente → En proceso → Finalizada; una solicitud Finalizada no se edita ni se elimina.
- **I2:** cada estado tiene un estilo distinto en las filas de la tabla.

## Reglas de cálculo

| Tipo | Fórmula |
|------|---------|
| FocoLED | jornadas × potencia (W) × tarifa (básico $50, reforzado $150) |
| Proyector | jornadas × (resolución: HD $2.000, Full HD $3.500 + soporte: mesa $0, trípode $500) |

Ejemplos: LUZ-0001 (FocoLED, 2 jornadas, 10 W, reforzado) = $3.000; LUZ-0002 (Proyector, 3 jornadas, Full HD, trípode) = $12.000.

## Arquitectura

```
cl.luzescena
├── model        Clases del negocio (ReservaIluminacion abstracta, FocoLED, Proyector, Organizador, Resumible, enums)
├── exception    Excepciones específicas (validación, código duplicado, solicitud bloqueada, persistencia)
├── dao          Interfaces DAO e implementaciones JDBC (todo el SQL está aquí)
├── repository   ReservaRepository: único punto de acceso a datos para los controladores
├── db           ConexionBD: parámetros de conexión centralizados
├── controller   Controladores JavaFX (MVC)
└── util         Utilidades de formato
```

Los controladores solo hablan con `ReservaRepository`, que depende de las interfaces DAO (inyectadas por constructor).

## Modelo de datos

```mermaid
erDiagram
    ORGANIZADOR ||--o{ RESERVA : solicita
    RESERVA ||--o| FOCO_LED : "es un"
    RESERVA ||--o| PROYECTOR : "es un"
    ORGANIZADOR {
        varchar codigo PK
        varchar nombre
        varchar correo
    }
    RESERVA {
        varchar codigo PK
        varchar tipo
        varchar descripcion
        int jornadas
        varchar estado
        varchar organizador_codigo FK
    }
    FOCO_LED {
        varchar reserva_codigo PK
        int potencia_watts
        varchar montaje
    }
    PROYECTOR {
        varchar reserva_codigo PK
        varchar resolucion
        varchar soporte
    }
```

## Cómo ejecutar

Requisitos: Java 21, Maven y MySQL 8.0.16 o superior.

1. Crear la base de datos y cargar los datos de prueba:
   ```
   mysql -u root -p < sql/luzescena.sql
   ```
2. Copiar `src/main/resources/db.properties.example` como `src/main/resources/db.properties` y ajustar usuario y clave
   (este archivo no se sube al repositorio).
3. Ejecutar:
   ```
   mvn clean javafx:run
   ```

## Trabajo colaborativo

Se trabaja con ramas por funcionalidad (`feature/...`) integradas a `main`, y commits descriptivos de ambos integrantes.
