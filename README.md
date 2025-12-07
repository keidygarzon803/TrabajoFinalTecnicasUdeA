# Trabajo final técnicas de programación UdeA
## Modelo verbal del sistema

---

### 1. Título del proyecto
**Desarrollo de una aplicación de gestión de tareas pendientes (to-do list).**

### 2. Descripción general de la necesidad y del problema
En la vida cotidiana, las personas manejan múltiples actividades y responsabilidades laborales, personales y académicas. Sin embargo, muchas veces estas tareas se olvidan, se pierden o no se organizan adecuadamente, afectando la productividad y el cumplimiento de compromisos.

La necesidad principal del cliente es contar con una aplicación **sencilla, visual y accesible**, que le permita registrar, visualizar y marcar como completadas sus tareas pendientes. Actualmente, el cliente usa notas en el celular o recordatorios escritos, lo cual no garantiza organización ni seguimiento.

**La aplicación propuesta ofrece una solución práctica para:**
*  **Evitar** el olvido de tareas.
*  **Organizar** pendientes de manera clara.
*  **Reducir** estrés por mala gestión del tiempo.
*  **Ver progreso** mediante tareas completadas.

---

### 3. Descripción detallada de los procesos del sistema

####  Módulo 1: Gestión de tareas
* **Crear:** Introducir un título (y opcionalmente una descripción).
* **Guardar:** Almacenar la tarea en la lista principal.
* **Listar:** Mostrar todas las tareas pendientes en pantalla.

####  Módulo 2: Actualización del estado
* **Marcar:** Definir una tarea como completada mediante *checkbox* o botón.
* **Visualizar:** Cambiar visualmente el estado (tachado, color diferente, o moverla a una sección de completadas).

####  Módulo 3: Eliminación de tareas
* Eliminar una tarea pendiente.
* Eliminar una tarea completada.
* Confirmar la eliminación para evitar acciones accidentales.

####  Módulo 4: Interfaz Gráfica (JavaFX)
* Lista de tareas pendientes.
* Lista de tareas completadas (opcional).
* Campo de texto para agregar tareas.
* Botones de acción (*Agregar, Eliminar, Marcar*).

---

### 4. Alcance esperado
* Registro de nuevas tareas con un **título obligatorio**.
* Visualización de todas las tareas (pendientes y completadas).
* Actualización del estado de las tareas (marcar como completadas o revertir).
* Interfaz gráfica funcional e intuitiva desarrollada en **JavaFX**.
* **Almacenamiento local básico** para persistencia de datos automática.
* Manejo de errores (validación de campos vacíos).
* Eliminación de tareas en cualquier estado.

---

### 5. Requisitos del sistema

#### 5.1 Requisitos funcionales
1. El sistema debe permitir **agregar** una nueva tarea con un título.
2. El sistema debe **mostrar** la lista de tareas pendientes.
3. El sistema debe permitir **marcar** una tarea como completada.
4. El sistema debe permitir **desmarcar** una tarea complet


