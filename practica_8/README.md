# SearchEngine — Streams

Motor de búsqueda de documentos de texto desarrollado en **Java**, diseñado como práctica académica para la materia **SIS-211**. El proyecto demuestra el uso intensivo de **programación funcional** y la API de **Streams** de Java para implementar todas las operaciones del sistema: indexación, búsqueda, ranking y presentación de resultados.

## Descripción General

El sistema permite indexar documentos de texto desde el sistema de archivos, construir un **índice invertido** en memoria y realizar búsquedas por palabras clave con dos algoritmos de ranking intercambiables. Toda la aplicación se ejecuta desde una **interfaz de consola interactiva** con un menú principal basado en un *dispatch table* funcional.

### Características Principales

- **Índice invertido** basado en `HashMap` para búsquedas rápidas por término
- **Dos algoritmos de ranking**: Term Frequency (TF) y TF-IDF
- **Pipeline funcional** en todas las operaciones (sin variables intermedias mutables)
- **Procesamiento de texto**: tokenización, normalización y eliminación de *stop words* (inglés y español)
- **Records inmutables** para representar documentos y resultados
- **Dispatch table** (`Map<String, Runnable>`) en lugar de `switch/case`
- **Optional** para validación segura de entrada del usuario
- Lectura de archivos con **NIO.2** y streams de archivos

## Arquitectura

El proyecto sigue una arquitectura modular basada en **interfaces** con implementaciones concretas, organizada en 5 paquetes:

```
src/
├── App.java                          # Punto de entrada y UI de consola
├── core/
│   ├── interfaces/
│   │   ├── IDocument.java            # Contrato de documento
│   │   ├── IDocumentReader.java      # Contrato de lectura de archivos
│   │   ├── IIndexer.java             # Contrato de indexación
│   │   ├── IRanker.java              # Contrato de ranking (@FunctionalInterface)
│   │   ├── ISearcher.java            # Contrato de búsqueda
│   │   └── ITextProcessor.java       # Contrato de procesamiento de texto
│   └── models/
│       ├── Document.java             # Record inmutable de documento
│       ├── SearchResult.java         # Record inmutable de resultado
│       └── TextProcessor.java        # Tokenización, normalización, stop words
├── indexing/
│   └── HashTableIndexer.java         # Índice invertido con HashMap
├── io/
│   └── FileDocumentReader.java       # Lector de archivos con NIO.2
├── ranking/
│   ├── TermFrequencyRanker.java      # Ranking por frecuencia de términos
│   └── TfIdfRanker.java             # Ranking por TF-IDF
└── search/
    └── BasicSearcher.java            # Motor de búsqueda con pipeline funcional
```

## Patrones de Programación Funcional

| Patrón | Uso en el proyecto |
|---|---|
| **Streams** | Indexación, búsqueda, renderizado de menús, estadísticas |
| **Dispatch Table** | `Map<String, Runnable>` para el menú principal y submenús |
| **Optional** | Validación de entrada, búsqueda de documentos, parseo seguro de enteros |
| **Consumer / Runnable** | Acciones del menú como referencias a métodos (`App::searchDocuments`) |
| **Composición funcional** | Pipeline `tokenize → normalize → removeStopWords` en `ITextProcessor` |
| **Records inmutables** | `Document` y `SearchResult` como datos inmutables |
| **@FunctionalInterface** | `IRanker` como interfaz funcional con un único método abstracto |
| **Method references** | `indexer::indexDocument`, `System.out::println`, `lowerName::endsWith` |
| **computeIfAbsent** | Inserción atómica en el índice invertido |

## Algoritmos de Ranking

### Term Frequency (TF)

Calcula la relevancia sumando las ocurrencias de cada término del *query* dentro del documento:

```
Score = Σ count(queryTerm en documento)
```

### TF-IDF (Term Frequency — Inverse Document Frequency)

Pondera la frecuencia del término por su rareza en el corpus completo:

```
TF-IDF(term) = TF(term) × log(N / (1 + DF(term)))
Score = Σ TF-IDF(queryTerm)
```

Donde:
- **TF** = frecuencia del término en el documento
- **N** = número total de documentos en el corpus
- **DF** = número de documentos que contienen el término

## Cómo Ejecutar

### Requisitos

- **Java 17** o superior (usa *records*, *text blocks* y `Pattern.results()`)

### Compilación y ejecución

```bash
# Compilar
javac -d bin src/**/*.java src/App.java

# Ejecutar
java -cp bin App
```

### Uso desde VS Code

1. Abrir la carpeta del proyecto en VS Code
2. Instalar la extensión **Extension Pack for Java**
3. Ejecutar `App.java` desde el botón ▶ o presionar `F5`

## Menú de la Aplicación

```
=============== COMMAND INTERFACE ===============
1. SEARCH DATABANKS          → Buscar documentos por palabras clave
2. INDEX DOCUMENTS           → Indexar documentos desde carpeta, archivo o samples
3. VIEW INDEXED NODES        → Ver documentos indexados con metadatos
4. CHANGE RANKING PROTOCOL   → Cambiar entre TF y TF-IDF
5. SYSTEM STATISTICS         → Ver estadísticas del índice y top 10 términos
6. PURGE INDEX               → Limpiar el índice completo
0. DISCONNECT                → Salir de la aplicación
```

## Documentos de Ejemplo

El directorio `sample_documents/` incluye 5 documentos de texto sobre temas de tecnología listos para indexar:

| Archivo | Tema |
|---|---|
| `cloud_computing.txt` | Computación en la nube |
| `data_structures.txt` | Estructuras de datos |
| `programming.txt` | Programación |
| `search_engines.txt` | Motores de búsqueda |
| `technology.txt` | Tecnología |

## Estructura de Carpetas

| Carpeta | Contenido |
|---|---|
| `src/` | Código fuente Java |
| `bin/` | Archivos `.class` compilados |
| `lib/` | Dependencias externas (vacío — sin dependencias) |
| `sample_documents/` | Documentos de ejemplo para pruebas |
