# PersonalForm — Formulario de Presentación Personal

Aplicación de escritorio desarrollada en **Java Swing** que implementa un formulario de presentación personal con interfaz gráfica. Permite al usuario ingresar su nombre, apellido, edad y carrera, y muestra la información recopilada en una ventana emergente.

## Descripción General

El proyecto es una práctica de laboratorio para la materia **SIS-211** enfocada en los fundamentos de **Java Swing**: creación de ventanas, uso de componentes básicos (`JLabel`, `JTextField`, `JButton`), organización visual con *Layout Managers* y captura de eventos.

### Funcionalidades

- **Formulario con 4 campos**: nombre, apellido, edad y carrera
- **Botón "Mostrar Información"**: muestra los datos ingresados en un `JOptionPane`
- **Botón "Limpiar"**: reinicia todos los campos del formulario
- **Validación de entrada**:
  - Verifica que todos los campos estén completos
  - Verifica que la edad sea un número entero válido entre 1 y 120
- **Fondo degradado** personalizado con `GradientPaint`
- **Accesibilidad**: tooltips descriptivos, nombres accesibles y asociación label-campo

## Arquitectura

```
src/
├── App.java              # Punto de entrada — inicializa Swing en el EDT
├── Window.java           # Ventana principal — formulario y lógica de eventos
└── ui/
    ├── Button.java       # JButton personalizado con estilos y click listener
    ├── InputField.java   # JTextField personalizado con estilos
    ├── Label.java        # JLabel personalizado con tipografía consistente
    └── Panel.java        # JPanel con soporte para fondo degradado (gradient)
```

### Diagrama de componentes

```
┌──────────────────────────────────────────────┐
│  Window (JFrame)                             │
│  ┌────────────────────────────────────────┐  │
│  │  Panel (fondo degradado)               │  │
│  │  ┌──────────────────────────────────┐  │  │
│  │  │  Panel (formulario)              │  │  │
│  │  │                                  │  │  │
│  │  │  Label: "Formulario de ..."      │  │  │
│  │  │                                  │  │  │
│  │  │  Label: "Nombre:"   [InputField] │  │  │
│  │  │  Label: "Apellido:" [InputField] │  │  │
│  │  │  Label: "Edad:"     [InputField] │  │  │
│  │  │  Label: "Carrera:"  [InputField] │  │  │
│  │  │                                  │  │  │
│  │  │  [Mostrar Información] [Limpiar] │  │  │
│  │  └──────────────────────────────────┘  │  │
│  └────────────────────────────────────────┘  │
└──────────────────────────────────────────────┘
```

## Componentes Personalizados (`ui/`)

| Componente | Extiende | Descripción |
|---|---|---|
| **`Button`** | `JButton` | Botón con estilos predeterminados (color, fuente, cursor de mano) y método `setOnClickListener(Runnable)` para asignar acciones de forma simplificada |
| **`InputField`** | `JTextField` | Campo de texto con estilos consistentes (fuente, bordes redondeados, color de caret). Delega `getText()` directamente a `JTextField` |
| **`Label`** | `JLabel` | Etiqueta con tipografía Segoe UI Bold 14pt y color blanco predeterminado |
| **`Panel`** | `JPanel` | Panel con soporte para fondo degradado vertical usando `GradientPaint` y `RenderingHints` para suavizado |

## Conceptos Swing Utilizados

| Concepto | Clase/Método | Uso en el proyecto |
|---|---|---|
| `JFrame` | `Window` | Ventana principal de la aplicación |
| `JPanel` | `Panel` | Contenedores para organizar componentes y pintar fondos |
| `JLabel` | `Label` | Etiquetas descriptivas para cada campo |
| `JTextField` | `InputField` | Campos de entrada de texto |
| `JButton` | `Button` | Botones de acción (enviar / limpiar) |
| `GridBagLayout` | `Window.buildFormPanel()` | Organización responsiva del formulario en filas y columnas |
| `BorderLayout` | `Window` | Layout del frame principal y panel de fondo |
| `ActionListener` | `Button.setOnClickListener()` | Captura de eventos de click mediante lambda |
| `JOptionPane` | `Window.handleSubmit()` | Ventanas emergentes para mostrar información y errores |
| `GradientPaint` | `Panel.paintComponent()` | Fondo degradado personalizado |
| `SwingUtilities.invokeLater` | `App.main()` | Inicialización segura en el Event Dispatch Thread |

## Validaciones Implementadas

| Validación | Comportamiento |
|---|---|
| Campos vacíos | Muestra un `JOptionPane` de advertencia pidiendo completar todos los campos |
| Edad no numérica | Muestra un `JOptionPane` de error indicando que la edad debe ser un número entero |
| Edad fuera de rango | Muestra un `JOptionPane` de advertencia si la edad no está entre 1 y 120 |

## Mejoras de Accesibilidad (a11y)

- **Tooltips**: cada campo y botón tiene un `setToolTipText()` descriptivo que aparece al pasar el mouse
- **Nombres accesibles**: cada `InputField` tiene un `accessibleName` configurado via `getAccessibleContext().setAccessibleName()`
- **Asociación label-campo**: cada `Label` se asocia a su `InputField` correspondiente con `label.setLabelFor(inputField)`, permitiendo que lectores de pantalla identifiquen la relación
- **Tamaño mínimo**: la ventana tiene un `setMinimumSize()` para evitar que se reduzca hasta ser inutilizable

## Cómo Ejecutar

### Requisitos

- **Java 17** o superior (usa *text blocks*)

### Compilación y ejecución

```bash
# Compilar
javac -d bin src/ui/*.java src/Window.java src/App.java

# Ejecutar
java -cp bin App
```

### Uso desde VS Code

1. Abrir la carpeta del proyecto en VS Code
2. Instalar la extensión **Extension Pack for Java**
3. Ejecutar `App.java` desde el botón ▶ o presionar `F5`

## Estructura de Carpetas

| Carpeta | Contenido |
|---|---|
| `src/` | Código fuente Java |
| `src/ui/` | Componentes de interfaz personalizados |
| `bin/` | Archivos `.class` compilados |
| `lib/` | Dependencias externas (vacío — sin dependencias) |
