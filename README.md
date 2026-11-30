# Gestor de eventos — Centro de Convenciones

Aplicación de escritorio en Java Swing para organizar solicitudes, actividades, ambientes y eventos. Las estructuras de datos del proyecto se conservan y se consumen desde `ServicioGestorEventos`; la ventana no manipula directamente las reglas de negocio.

## Abrir y ejecutar en NetBeans

1. Abrir NetBeans y elegir **File > Open Project**.
2. Seleccionar esta carpeta (`Proyecto_Programacion_3`).
3. Ejecutar el proyecto. La clase principal configurada es `Implement.Main`.
4. Para comprobar la lógica, ejecutar el objetivo Ant `test`.

El proyecto no requiere bibliotecas externas. Está configurado para JDK 21 y usa Swing.

## Desde terminal

Con Apache Ant disponible:

```sh
ant clean test
ant run
ant jar
```

También se puede compilar con JDK 21 directamente:

```sh
javac -encoding UTF-8 -d build/classes Implement/*.java
javac -encoding UTF-8 -cp build/classes -d build/test-classes tests/Implement/*.java
java -ea -cp "build/classes;build/test-classes" Implement.PruebaReglasEvento
java -ea -cp "build/classes;build/test-classes" Implement.PruebaServicioGestorEventos
java -cp build/classes Implement.AppNetBeans
```

## Funciones incluidas

- Inicio con conteos de solicitudes pendientes y eventos programados/finalizados.
- Registro de solicitudes y actividades, con listas desplegables para tipo, ambiente y responsable.
- Revisión de pendientes: aprobación bloqueada si se cruza el mismo ambiente/fecha/horario; rechazo con confirmación.
- Programación con navegación anterior/siguiente y cancelación confirmada; las actividades de eventos cancelados ya no bloquean ambientes.
- Finalización automática de eventos cuyo horario de última actividad ya terminó, con registro en historial.
- Búsqueda de ambientes por capacidad mínima y todas las características indicadas.
- Consulta por tipo mediante el árbol binario y el historial mostrado de más reciente a más antiguo.
- Tablas actualizadas tras las operaciones; estados con texto y color.

Los datos iniciales son demostrativos y se crean en memoria cada vez que se inicia la aplicación; todavía no hay persistencia en archivos o base de datos.

## Organización

- `Implement/`: clases de datos, estructuras, servicio de negocio y aplicación Swing.
- `tests/Implement/`: pruebas ejecutables con aserciones Java.
- `nbproject/`: metadatos y objetivos Ant para abrir el proyecto desde NetBeans.
