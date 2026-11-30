# Refugio Matching

Sistema de recomendación y *matching* para la adopción de mascotas en un refugio de Quito.
Proyecto de **Programación III – Estructuras de Datos y Algoritmos en Java** (UDLA).

## Problema

En los refugios de Quito el emparejamiento entre adoptantes y animales se hace "a ojo": es lento, no deja registro y puede terminar en devoluciones por incompatibilidad. Además, los animales adultos y seniors pasan mucho más tiempo esperando. Refugio Matching recomienda a cada adoptante los animales con los que tiene mayor afinidad y da visibilidad a los que llevan más tiempo en el refugio, sin recomendar nunca un animal poco compatible solo por urgencia.

## Integrantes

| Integrante | GitHub | Responsabilidad |
|---|---|---|
| Zaid Chamorro | [@zaid290](https://github.com/zaid290) | Módulo 3 (motor de recomendación) y Módulo 4 (prioridad) |
| Esteban Chapaca | [@Esteban201020](https://github.com/Esteban201020) | Módulo 1 (registro de animales) y archivos CSV |
| Mahe Paredes | [@maheparedes](https://github.com/maheparedes) | Perfil del adoptante, preferencias y validación de cédula; Módulos 5 y 6 en el Progreso 3 |

## Estado del proyecto

| Módulo | Estado |
|---|---|
| 1. Registro de animales | Implementado (Progreso 2) |
| 2. Registro de adoptantes y precalificación | Parcial: perfil, preferencias y validación de cédula. El árbol binario de búsqueda y el árbol de decisión quedan para el Progreso 3 |
| 3. Motor de recomendación | Implementado (Progreso 2) |
| 4. Priorización por tiempo en refugio | Parcial: el índice de prioridad ya se usa en el motor. La cola de los más prioritarios queda para el Progreso 3 |
| 5. Historial de adopciones y reportes | Progreso 3 |
| 6. Visitas domiciliarias y seguimiento | Progreso 3 |

## Cómo ejecutar

1. En IntelliJ IDEA, ve a **File → Open…** y elige la carpeta `refugio-matching`.
2. En **File → Project Structure → Project**, selecciona el SDK **24**.
3. Abre `src/ec/udla/refugio/App.java` y ejecútalo (botón ▶ junto a `main`).

El programa lee `data/animales.csv` y `data/adoptantes.csv`, así que debe ejecutarse con la carpeta del proyecto como directorio de trabajo (es lo que IntelliJ usa por defecto). Cada cambio en los animales se guarda solo en `data/animales.csv`.

## Qué hace cada pestaña

1. **Registrar animal** (Módulo 1): ficha del animal con su evaluación de temperamento. El id se asigna solo y se valida la capacidad del refugio (30 lugares).
2. **Buscar y editar** (Módulo 1): búsqueda binaria por id (muestra cuántas comparaciones hizo), edición de la ficha, deshacer con una pila de hasta 20 cambios y cambio de estado de adopción.
3. **Listado y filtros** (Módulo 1): filtros por especie, edad, tamaño y estado con búsqueda secuencial. La columna de prioridad muestra el índice del Módulo 4.
4. **Recomendación** (Módulo 3): perfil del adoptante, top-N de animales más compatibles, explicación del puntaje de cada uno y consulta de por qué un animal no aparece.

## Estructuras y algoritmos implementados

| Estructura o algoritmo | Dónde | Para qué |
|---|---|---|
| `ArrayList` ordenada por id | `Refugio` | Guardar los animales; agregar al final mantiene el orden |
| Búsqueda binaria | `Refugio.buscarPorId` | Encontrar un animal por id en O(log n) |
| Búsqueda secuencial | `Refugio.filtrar`, `MotorRecomendacion.recomendar` | Filtrar animales y recorrer los candidatos, O(n) |
| Pila (`ArrayDeque`) | `Refugio.editarFicha` y `deshacerUltimoCambio` | Deshacer la última edición, O(1) |
| Arreglos de tamaño fijo | `Preferencia` (pesos e importancias), `Compatibilidad` (similitudes) | Un valor por cada uno de los 6 criterios |
| Promedio ponderado | `CalculadoraAfinidad` | Afinidad entre un animal y un adoptante |
| Cola con prioridad (`PriorityQueue`, min-heap de tamaño N) + `Comparable` | `MotorRecomendacion.recomendar`, `Compatibilidad.compareTo` | Quedarse con los N mejores en O(n log N) |
| Algoritmo módulo 10 | `ValidadorCedula` | Validar el dígito verificador de la cédula |

## Datos de prueba

- `data/animales.csv`: 30 animales de ejemplo (perros y gatos) con fechas de ingreso calculadas al 29 de noviembre de 2026.
- `data/adoptantes.csv`: 3 adoptantes de ejemplo. Sus cédulas son ficticias: cumplen el formato y el dígito verificador, pero no pertenecen a ninguna persona.

## Estructura

```
refugio-matching/
├── README.md
├── refugio-matching.iml
├── data/
│   ├── animales.csv
│   └── adoptantes.csv
├── docs/                         # informes, presentación y diagrama UML
└── src/ec/udla/refugio/
    ├── App.java
    ├── modelo/                   # Animal, Perro, Gato, Temperamento, Adoptante, Preferencia, Compatibilidad…
    ├── registro/                 # Refugio y ValidadorCedula
    ├── recomendacion/            # MotorRecomendacion y CalculadoraAfinidad
    ├── prioridad/                # GestorPrioridad
    ├── persistencia/             # ArchivoCSV
    ├── interfaz/                 # ventana y pestañas en Swing
    ├── historial/                # Módulo 5 (Progreso 3)
    └── visitas/                  # Módulo 6 (Progreso 3)
```

## Ramas

- `main`: versión estable de cada entrega.
- `develop`: integración del trabajo de los tres integrantes.
