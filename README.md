# Turnos del banco

Aplicación Java de terminal para registrar, atender, listar y retirar tickets.

## Ejecutar

Desde la carpeta `TurnosBanco`, con un JDK instalado:

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem src/*.java).FullName
java -cp out Main
```

## Estructuras de datos

- `Node<T>` y `Cola<T>` forman listas simplemente enlazadas con referencias al primero y al último. Cada tipo de atención conserva su orden de llegada.
- `ColaPrioridad` elige cuál de las tres colas atiende. Los preferenciales pasan primero. Después de dos generales, pasa un cambio si hay alguno en espera. Si en ese momento no hay cambios, el turno de cambio queda disponible y los generales siguen avanzando. Si solo quedan cambios, también se atienden.
- La opción 3 muestra el orden de atención. Para calcularlo, aplica las reglas de atención sobre una copia de las colas que conserva el valor actual del contador de generales.
- `ArbolTickets` es un árbol AVL de tickets pendientes. Busca por número para retirar un ticket. Como los números son consecutivos, las rotaciones evitan que el árbol se convierta en una cadena.
- `SistemaTurnos` asigna los números y actualiza la cola y el árbol al registrar, atender o retirar.

## Ejemplo

Si llegan en este orden los tickets #1 Cambio de moneda, #2 General, #3 General, #4 Preferencial y #5 General, la fila muestra el orden de atención **4, 2, 3, 1, 5**.

## Interfaz web (React)

La carpeta `frontend/` tiene la página en React (sin librerías extra, solo CSS). `src/ServidorApi.java` conecta esa página con `SistemaTurnos` sin modificar ninguna de sus clases.

```
frontend/src/
├── App.jsx                  estado de la página y acciones (registrar, atender, retirar)
├── api.js                   todas las llamadas al servidor Java
├── styles.css               colores y estilos
└── components/
    ├── Registrar.jsx        botones de tipo de ticket
    ├── TurnoActual.jsx      último ticket llamado + botón Atender
    ├── FilaEspera.jsx       fila + retirar
    └── TipoBadge.jsx        etiqueta de color por tipo
```

### Correrlo en tu computadora (dos terminales)

```bash
# Terminal 1: servidor Java (puerto 8080)
javac -encoding UTF-8 -d out src/*.java
java -cp out ServidorApi

# Terminal 2: página React con recarga automática (puerto 5173)
cd frontend
npm install
npm run dev
```

Abre http://localhost:5173. La consola de siempre sigue funcionando con `java -cp out Main`.

### Subirlo a Render (un solo servicio)

El `Dockerfile` compila la página y el servidor juntos: Java entrega la página y la API desde la misma dirección.

1. Sube esta carpeta a un repositorio de GitHub (el `.gitignore` ya excluye `out/`, `node_modules/` y `dist/`).
2. En Render: New → Web Service → elige el repositorio → Language: Docker → plan Free.
3. Cuando termine, abre la URL que te da Render.

Render gratis se duerme tras unos 15 minutos sin uso y la primera visita tarda hasta un minuto. Los datos están en memoria y se pierden al reiniciar.
