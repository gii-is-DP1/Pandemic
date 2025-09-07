# Plan de Pruebas

## 1. Introducción

Este documento describe el plan de pruebas para el proyecto **[Nombre del Proyecto]** desarrollado en el marco de la asignatura **Diseño y Pruebas 1** por el grupo **LX-XY**. El objetivo del plan de pruebas es garantizar que el software desarrollado cumple con los requisitos especificados en las historias de usuario y que se han realizado las pruebas necesarias para validar su funcionamiento.

## 2. Alcance

El alcance de este plan de pruebas incluye:

- Pruebas unitarias.
    - Pruebas unitarias de backend incluyendo pruebas servicios o repositorios
    - Pruebas unitarias de frontend: pruebas de las funciones javascript creadas en frontend.
    - Pruebas unitarias de interfaz de usuario. Usan la interfaz de usuario de nuestros componentes frontend.
- Pruebas de integración.  En nuestro caso principalmente son pruebas de controladores.

## 3. Estrategia de Pruebas

### 3.1 Tipos de Pruebas

#### 3.1.1 Pruebas Unitarias
Las pruebas unitarias se realizarán para verificar el correcto funcionamiento de los componentes individuales del software.

#### 3.1.2 Pruebas de Integración
Las pruebas de integración se enfocarán en evaluar la interacción entre los distintos módulos o componentes del sistema, nosotros las realizaremos a nivel de API, probando nuestros controladores Spring.

## 4. Herramientas y Entorno de Pruebas

### 4.1 Herramientas
- **Maven**: Gestión de dependencias y ejecución de las pruebas.
- **JUnit**: Framework de pruebas unitarias.
- **Jacoco**: Generación de informes de cobertura de código.
- **Jest**: Framework para pruebas unitarias en javascript.
- **React-test**: Liberaría para la creación de pruebas unitarias de componentes React.
- **Allure**: Plug-in para la creación de reportes de tests y generación de datos en csv.

### 4.2 Entorno de Pruebas
Las pruebas se ejecutarán en el entorno de desarrollo y, eventualmente, en el entorno de pruebas del servidor de integración continua.

## 5. Planificación de Pruebas

### 5.1 Cobertura de Pruebas

El informe de cobertura de pruebas se puede consultar [aquí](
https://html-preview.github.io/?url=https://raw.githubusercontent.com/gii-is-DP1/group-project-seed/main/target/site/jacoco/index.html).

### 5.2 Matriz de Trazabilidad

Para ver la matriz de trazabilidad completa, ir a [su archivo específico](Matriz de trazabilidad.md).
Esta tabla contiene las siguientes columnas:
- Name: nombre del test.
- Description: descripción del test.
- Duration: tiempo en milisegundos que ha tardado en ejecutarse el test.
- Status: estado del test, puede tomar los valores passed, skipped, failed, broken o unknown.
- Suite: indica el módulo al que pertenece el test.

### 5.3 Matriz de Trazabilidad entre Pruebas e Historias de Usuario

Para ver la matriz de trazabilidad completa, ir a [su archivo específico](Matriz de trazabilidad entre Pruebas e Historias de Usuario.md).
Por comodidad, como nos interesa comprobar que todas las historias de usuario estén cubiertas, se han agrupado todos los tests y tan sólo indicado cuántos tests para cada historia hay.
La tabla contiene las siguientes columnas:
- Story: Historia de usuario a la que se refiere el test, personalizada dentro de las posibilidades de estas.
- Feature: módulo al que se pone en prueba.
- Epic: qué esta probando los tests de dicha historia.
- Columnas de estado: columnas que toman los valores Passed, Skipped, Failed, Broken y Unknown. Indican, respectivamente el número de test en cada estado que se tiene.

## 6. Criterios de Aceptación

- Todas las pruebas unitarias deben pasar con éxito antes de la entrega final del proyecto.
- La cobertura de código debe ser al menos del 70%.
- No debe haber fallos críticos en las pruebas de integración y en la funcionalidad.

## 7. Incidencias

Conforme hemos ido realizando pruebas nos hemos encontrado que algunas, una cantidad ínfima en comparación a la totalidad de las pruebas realizadas, fallan aleatoriamente. La mayoría de estas pruebas tienen que ver con el tratamiento de cartas que es una componente aleatoria y, aunque hemos intentado eliminar la aleatoriedad de los tests no hemos sido capaces.

Aun así, consideramos que al fallar, más o menos, 1 de cada 15 construcciones no suponen un problema mayor en este momento, ya que si fuese un problema de nuestro código estos tests fallarían siempre.

Cuando tengamos el producto terminado o casi, volveremos a estos tests para intentar ver cuando y porqué fallan, sin embargo, ahora mismo no lo consideramos prioritario.

## 8. Conclusión

Este plan de pruebas establece la estructura y los criterios para asegurar la calidad del software desarrollado. Es responsabilidad del equipo de desarrollo y pruebas seguir este plan para garantizar la entrega de un producto funcional y libre de errores.
