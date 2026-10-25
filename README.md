\# Procesador de Lenguajes — MyJS



\*\*Grupo 63 · Universidad Politécnica de Madrid\*\*



Implementación en Java de un procesador para un subconjunto del lenguaje JavaScript, desarrollado para la asignatura de \*\*Procesadores de Lenguajes\*\*.



\## Descripción



El proyecto implementa las principales fases del procesamiento de un lenguaje:



\- Análisis léxico.

\- Análisis sintáctico ascendente mediante LR.

\- Análisis semántico.

\- Gestión de la tabla de símbolos.

\- Detección y registro de errores.



\## Características del lenguaje



Las opciones asignadas al Grupo 63 son:



| Elemento | Implementación |

|---|---|

| Sentencia repetitiva | `do-while` |

| Análisis sintáctico | Ascendente LR |

| Operador especial | `\\|=` |

| Comentarios de línea | `//` |

| Cadenas de texto | Comillas simples (`'...'`) |



\## Estructura del proyecto



```text

src/

└── main/

&#x20;   ├── java/

&#x20;   │   └── myjs/

&#x20;   │       ├── Main.java

&#x20;   │       ├── lexer/

&#x20;   │       ├── parser/

&#x20;   │       ├── semantico/

&#x20;   │       ├── ts/

&#x20;   │       └── errores/

&#x20;   └── resources/

&#x20;       └── gramatica.txt

```



\- \*\*`lexer/`\*\*: análisis léxico y representación de tokens.

\- \*\*`parser/`\*\*: gramática, generación de tablas LR y análisis sintáctico.

\- \*\*`semantico/`\*\*: análisis semántico y tipos de datos.

\- \*\*`ts/`\*\*: tabla de símbolos.

\- \*\*`errores/`\*\*: componentes de gestión de errores.

\- \*\*`resources/`\*\*: gramática del lenguaje.



\## Pruebas



El repositorio contiene archivos de entrada para probar el procesador, entre ellos `PE1.txt`, `PE1\_OK.txt` y varios archivos `Prueba\*.txt`.



Los resultados generados durante la ejecución no se incluyen en el control de versiones cuando están dentro de las carpetas excluidas por `.gitignore`.



\## Memoria del proyecto



La memoria final del Grupo 63 está disponible en el archivo \[`MEMORIAFINALGrupo63.pdf`](MEMORIAFINALGrupo63.pdf).



\## Tecnologías



\- Java

\- Git y GitHub



\## Ejecución



El proyecto no incluye actualmente una configuración de Maven o Gradle. Las instrucciones de compilación y ejecución deben adaptarse a la configuración del entorno Java utilizado.



\## Contexto académico



\*\*Asignatura:\*\* Procesadores de Lenguajes  

\*\*Grupo:\*\* 63  

\*\*Proyecto:\*\* Procesador de lenguaje MyJS

