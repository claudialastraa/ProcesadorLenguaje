\# Procesador de Lenguajes — MyJS (Grupo 63)



Implementación en Java de un procesador para un subconjunto del lenguaje JavaScript, denominado \*\*MyJS\*\*, desarrollada para la asignatura de Procesadores de Lenguajes.



El proyecto implementa las principales fases de un compilador: análisis léxico, análisis sintáctico ascendente, análisis semántico, gestión de tablas de símbolos y detección de errores.



\## Características



\- \*\*Análisis léxico:\*\* reconocimiento de tokens y palabras reservadas.

\- \*\*Análisis sintáctico:\*\* análisis ascendente mediante un parser LR.

\- \*\*Análisis semántico:\*\* comprobaciones semánticas del lenguaje.

\- \*\*Tabla de símbolos:\*\* gestión de identificadores y ámbitos.

\- \*\*Gestión de errores:\*\* recopilación de errores durante el procesamiento.

\- \*\*Gramática:\*\* definición de las reglas sintácticas de MyJS.



\## Opciones asignadas al grupo 63



\- \*\*Sentencia repetitiva:\*\* `do-while`

\- \*\*Técnica de análisis sintáctico:\*\* ascendente LR

\- \*\*Operador especial:\*\* `|=`

\- \*\*Comentarios:\*\* comentarios de línea `//`

\- \*\*Cadenas:\*\* delimitadas por comillas simples (`'...'`)



\## Estructura del proyecto



```text

src/

└── main/

&#x20;   ├── java/

&#x20;   │   └── myjs/

&#x20;   │       ├── Main.java

&#x20;   │       ├── errores/

&#x20;   │       ├── lexer/

&#x20;   │       ├── parser/

&#x20;   │       ├── semantico/

&#x20;   │       └── ts/

&#x20;   └── resources/

&#x20;       └── gramatica.txt

```



\- `lexer/`: componentes del análisis léxico.

\- `parser/`: gramática y análisis sintáctico LR.

\- `semantico/`: análisis semántico y tipos de datos.

\- `ts/`: tabla de símbolos.

\- `errores/`: componentes relacionados con la gestión de errores.

\- `resources/`: archivos de recursos, incluida la gramática.



\## Tecnologías



\- Java

\- Flex y Bison como herramientas de apoyo al diseño y comprobación de la gramática, según la memoria del proyecto.



\## Ejemplos y pruebas



El repositorio incluye archivos de prueba para comprobar el comportamiento del procesador. Consulta los ejemplos incluidos para ver los programas de entrada y los resultados generados.



\## Ejecución



El proyecto no incluye actualmente un archivo de configuración de Maven o Gradle. Las instrucciones exactas de compilación y ejecución se documentarán una vez comprobadas las dependencias y el funcionamiento de `Main.java`.



\## Contexto académico



Proyecto realizado para la asignatura de \*\*Procesadores de Lenguajes\*\*. Grupo 63.



