# Documento de diseño del sistema

## Introducción
El objetivo del documento es describir las decisiones de diseño tomadas durante el desarrollo de la aplicación, incluyendo las alternativas evaluadas, los patrones de diseño aplicados y los camios/refactorizaciones implementadas para mejorar la calidad del código y las pruebas.
Este documento cubre las decisiones de diseño arquitectónico y orientado a objetos, así como las refactorizaciones realizadas para optimizar la estructura y la capacidad de pruebas.

## Diagrama(s) UML:

### Diagrama de Dominio/Diseño
Debido a la complejidad del sistema, hemos decidido separar los diagramas en varios.

#### Herencias básicas
![Herencias básicas](../diagrams/complete.png)

#### Diagrama del juego simplificado
![Diagrama del juego simplificado](../diagrams/simplified.png)

#### Herencia de las cartas
![Herencia de las cartas](../diagrams/cards.png)

#### Módulos sociales y estadísticos
![Módulos sociales y estadísticos](../diagrams/social.png)

#### Excepciones
![Excepciones: Bad Request](../diagrams/exceptions-badrequest.png)
![Excepciones: Resource Not Found](../diagrams/exceptions-resourcenotfound.png)
![Excepciones: Otras](../diagrams/exceptions.png)

#### DTOs
![DTOs](../diagrams/dto.png)

### Diagrama de Capas (incluyendo Controladores, Servicios y Repositorios)
![Diagrama de capas](../diagrams/layers.png)

#### Interacción de los servicios
![Interacción de los servicios](../diagrams/services.png)

## Descomposición del mockups del tablero de juego en componentes
En esta sección procesaremos los mockups del tablero de juego detallando qué mostrará cada uno de los componentes de estos.

### Tablero general:
![Descomposición en componentes del tablero de juego](../images/GameBoard_General.png)
Veamos, por color, los elementos de la pantalla:
- En rojo, la **barra de navegación**, visible desde cualquier vista del sistema, permite desplazarse rápidamente entre las diferentes componentes de la aplicación. Tenemos, por orden de aparicia:
    
  - La pantalla principal, accesible desde el logo 'Pandemic'
  - Las vistas de lobbies, desde donde el usuario podrá crear nuevas partidas o unerte a alguna existente.
  - El módulo estadístico, donde el usuario podrá consultar los logros que ha ido consiguiendo.
  - El módulo social, desde el cual el usuario podrá gestionar a sus amigos.
  - El módulo de mensajes, donde el usuario podrágestionar solicitudes e invitaciones.

- En naranja, el **tablero**, que mostrará cómo va el juego. Compuesto de diferentes subcomponentes colocados sobre el mapa, que veremos más adelante.
- En verde, los **botones de visibilidad**, que permitirán hacer visibles algunos subcomponentes del sistema.
- En azul, las **cartas del usuario**, donde se mostrarán las cartas que el usuario tiene en mano.
- En morado, el **botón de cerrar sesión**, que permitirá al usuario cerrar sesión en cualquier momento.

### Componentes del mapa de juego
![Componentes del mapa](../images/GameBoard_Components.png)
Vamos a ver ahora la información que muestra el mapa de juego.

- En rojo, las **ciudades**, botones que permitirán al usuario desplazarse a estas.
- En naranja, los **mazos de cartas** que mostrarán las últimas cartas descartadas de cada mazo.
- En morado, la **información sobre el estado de la partida** que mostrará la situación del juego. Entre ellas tenemos:

    - En los alrededores de cada ciudad, **viruses** y **posición actual de los jugadores**.
    - Arriba a la izquierda, el **índice de propagaciónactual **.
    - Arriba a la derecha, el **índice de infección actual**.

![Chat](../images/GameBoard_Chat.png)
En rojo, se resalta el **chat**, que funcionará a tiempo real.

![Información auxiliar](../images/GameBoard_CharacterInfo.png)
En rojo se resalta la pestaña que muestra el botón 'Show Character and Actions Info', que da información relevante a qué puede hacer un jugador en su turno.

## Documentación de las APIs
Se considerará parte del documento de diseño del sistema la documentación generada para las APIs, que debe incluir como mínimo, una descripción general de las distintas APIs/tags  proporcionadas. Una descripción de los distintos endpoints y operaciones soportadas. Y la especificación de las políticas de seguridad especificadas para cada endpoint y operación. Por ejemplo: “la operación POST sobre el endpoint /api/v1/game, debe realizarse por parte de un usuario autenticado como Player”.

Si lo desea puede aplicar la aproximación descrita en https://vmaks.github.io/2020/02/09/how-to-export-swagger-specification-as-html-or-word-document/ para generar una versión en formato Word de la especificación de la API generada por OpenAPI, colgarla en el propio repositorio y enlazarla en esta sección del documento.  En caso contrario debe asegurarse de que la interfaz de la documentación open-api de su aplicación está accesible, funciona correctamente, y está especificada conforme a las directrices descritas arriba.

## Patrones de diseño y arquitectónicos aplicados
En esta sección de especificar el conjunto de patrones de diseño y arquitectónicos aplicados durante el proyecto.

### Patrón: Modelo-Vista-Controlador (MVC)
*Tipo*: Diseño

*Contexto de Aplicación*

Se divide la funcionalidad de la aplicación en 3 o 4 clases: la clase entidad, la de repositorio, la de servicio y el controlador.
Aunque es un patrón con el que hemos trabajado previamente y que nos resulta cómodo, es una decisión impuesta al usar Spring.

*Clases o paquetes creados*
- model
- services
- repositories
- controllers

*Ventajas alcanzadas al aplicar el patrón*

Este patrón nos permite diferenciar fácilmente la lógica de las reglas de negocio (en el módulo service) de las entidades de datos (módulos model y repositories) y la comunicación con el frontend (módulo controllers). Esta diferenciación facilita la organización del trabajo y la optimización de las operaciones.

### Patrón: Domain Model
*Tipo*: Arquitectónico

*Contexto de la Aplicación*

A la hora de diseñar el backend, lo hemos enfocado como un conjunto de entidades interrelacionadas entre sí. De esta forma tenemos, por ejemplo, la entidad jugador que pertenece a una partida.

*Clases o paquetes creados*
- model
  - cards
    - gameCard
      - CityCard
      - CrisisCard
      - EpidemicCard
      - EventCard
      - GameCard
    - infectionCard
      - InfectionCard
    - Card
  - character
    - Ability
    - Character
  - city
    - BoardGraph
    - City
    - CityVirus
  - coordinate
    - Coordinate
    - CoordinateType
    - GameCoordinate
  - game
    - Game: GameDTO, LobbyDTO
  - social
    - ChatMessage
    - FriendRequest
    - InvitationMessage
  - statistic
    - Achievement
    - Statistics
  - user
    - Authorities
    - User: UserDTO, FriendDTO
  - virus
    - Virus
  - BaseEntity
  - NamedEntity
Y sus respectivos DTO, salvo en los casos indicados.

- util
  - enums
    - Colour
    - Difficulty
    - Metric
    - Phase
    - RequestStatus
    - StatusGame
    - TurnStage
    - Type
  - ActionResponse
  - CallMonitoringAspect
  - EntityUtils
  - RestPreconditions

*Ventajas alcanzadas al aplicar el patrón*

Aunque por el tamaño de nuestro proyecto el modelo ha resultado relativamente complejo, la utilización de este patrón nos ha permitido entender cómo afectan los cambios de estado de unas entidades a otras de forma mucho más sencilla. Además nos ha ayudado a la hora de comunicarnos con el frontend con relación a la partida, ya que casi sólo hemos necesitado trabajar con un objeto Game que contiene casi toda la información necesaria de la partida.

### Patrón: Service Layer
*Tipo*: Diseño

*Contexto de la Aplicación*

La lógica de la aplicación la hemos desarrollado, casi en su totalidad, en el módulo de servicio, separando los métodos en relación a qué entidad del modelo estaban relacionada.

*Clases o paquetes creados*
- services
  - cards
    - CardService
  - character
    - AbilityService
    - ActionService
    - CharacterService
  - city
    - CityService
    - CityVirusService
  - coordinate
    - CoordinateService
    - GameCoordinateService
  - game
    - GameService
    - LobbyService
  - social
    - FriendRequestService
    - InvitationMessageService
  - statistic
    - AchievementService
    - StatisticsService
  - user
    - AuthoritiesService
    - FileStorageService
    - UserService
  - virus
    - VirusService
  - util

*Ventajas alcanzadas al aplicar el patrón*

Al colocar toda o casi toda la lógica de negocio en la capa de servicio somos capaces de aumentar la cohesión y disminuir el acoplamiento de las capas de la aplicación, limitando en la mayoría de casos las relaciones de repositorios y servicios a sus correspondientes.

### Patrón: Data Mapper
*Tipo*: Diseño

*Contexto de la Aplicación*

Mediante la ayuda de un Data Mapper integrado en Spring, optimizamos la gestión y el acceso de la base de datos.

*Clases o paquetes creados*
- model
- repositories
  - cards
    - CardRepository
  - character
    - AbilityRepository
    - CharacterRepository
  - city
    - CityRepository
    - CityVirusRepository
  - coordinate
    - CoordinateRepository
    - GameCoordinateRepository
  - social
    - ChatMessageRepository
    - FriendRequestRepository
    - InvitationMessageRepository
  - statistic
    - AchievementRepository
    - StatisticsRepository
  - user
    - AuthoritiesRepositories
    - UserRepositories
  - virus
    - VirusRepository

*Ventajas alcanzadas al aplicar el patrón*

Conseguimos una comunicación más fluida con la base de datos, de forma que podemos trabajar con las entidades java sin tener que preocuparnos con la comunicación con la base de datos.

### Patrón: Identity field
*Tipo*: Diseño

*Contexto de la Aplicación*

Hacemos uso de la entidad BaseEntity para simplificar la identificación de los objetos en la base de datos al usar un campo numérico sintético 'id'.

*Ventajas alcanzadas al aplicar el patrón*

Al usar un campo sencillo y accesible como es un id numérico, podemos simplificar el acceso a la base de datos.

### Patrón: Prototype
*Tipo*: Diseño

*Contexto de la Aplicación*

Utilizamos el patrón prototype especialmente en la inicialización del juego, cuando tomamos de referencia los objetos base en la base de datos y los usamos para especializarlos a lo que necesitamos.

*Ventajas alcanzadas al aplicar el patrón*

Conseguimos crear elementos que tienen siempre los atributos necesarios de la forma más sencilla posible.

### Patrón: Builder
*Tipo*: Diseño

*Contexto de la Aplicación*

Al igual que el patrón prototype, usamos este patrón a la hora de crear nuevos elementos, especialmente a la hora de inicializar una partida.

*Ventajas alcanzadas al aplicar el patrón*

Al aplicar este patrón conseguimos disminuir la cantidad de código repetido y simplificar no solo el desarrollo sino la comprehensión del código.

### Patrón: Module
*Tipo*: Diseño

*Contexto de la Aplicación*

Aunque no estemos aplicando un patrón module puro ya que contamos con varios sub-módulos, el componente central de la aplicación, el archivo GameMatch.js sigue este patrón.

*Clases o paquetes creados*
- GameMatch.js

*Ventajas alcanzadas al aplicar el patrón*

Mediante el uso de este patrón conseguimos centralizar la funcionalidad de componente central.

### Patrón: Hooks
*Tipo*: Diseño

*Contexto de la Aplicación*

Mediante el uso de hooks conseguimos usar unas variables definidas en el módulo, como la localización de cada peón o cuántos virus tiene cada ciudad, que se actualizan a tiempo real mediante el uso de estados.

*Clases o paquetes creados*
- hooks
    - useForceReload.js
    - useWebSocket.js

*Ventajas alcanzadas al aplicar el patrón*:

Evitamos repetir lógica al añadir estados a los elementos que nos interesan para renderizar las vistas que se presentan a los usuarios.

### Patrón: Pagination
*Tipo*: Diseño

*Contexto de la Aplicación*

A la hora de listar las partidas estas se han organizado en páginas que el usuario puede hojear tal y como le interese.

*Ventajas alcanzadas al aplicar el patrón*

Conseguimos optimizar la carga de la aplicación. En la escala actual esto no supondría problema ya que no solemos contar con más de una partida, sin embargo, en un caso real con cientos de partidas simultáneas, la carga incesante de partidas podría ralentizar la renderización y, por tanto, la aplicación en sí.

## Decisiones de Diseño
Las decisiones de diseño generales se refieren a las elecciones clave tomadas al planificar y estructurar un sistema de software. Estas decisiones afectan a la arquitectura global y cómo se organiza el código a nivel alto, y son fundamentales para garantizar que el sistema cumpla con los requisitos funcionales y no funcionales (como rendimiento, escalabilidad, mantenibilidad, etc.).

### Arquitectura del sistema:
#### Opciones:
- **Consultas al backend**: el frontend le pregunta al backend el estado del sistema y realiza los cambios necesarios.
- **WebSockets**: el backend avisa al frontend cuando hay un cambio y le envía la información relevante.
#### Decisión:
Decidimos cambiar la implementación del sistema de la opción de consultas a los WebSockets ya que consideramos que, aunque sea más complejo y nos supusiese trabajo extra, la implementación de los WebSockets permite la interacción de varios jugadores sin problemas de latencias. Esto es importante sobre todo ya que queríamos implementar un chat a tiempo real, lo que se consigue de forma más fluida mediante los WebSockets.

### Gestión de Autenticación y Seguridad:
#### Opciones:
- **JSON Web Tokens:** JWT permite manejar sesiones de forma segura y estable sin necesidad de mantener el estado del servidor. Los tokens se envían con cada solicitud y permiten validar la autenticación sin necesidad de cookies o sesiones tradicionales.
- **OAuth:**
#### Decisión:
Finalmente, decidimos utilizar **JWT** ya que OAuth es más complejo de implementar y no nos parecía necesario para este tipo de aplicación, donde JWT cubre todas las necesidades de seguridad.

### Reducción de Código Repetitivo:
#### Opciones:
- Lombok: Lombok genera automáticamente métodos como getters, setters y constructores sin tener que escribirlos manualmente.
- Crear a mano los métodos necesarios: Los pros de hacer todos estos métodos básicos es poder crearlos a medida, teniendo en cuenta las restricciones de nuestro sistema 
- Investigar otros plug-ins
#### Decisión:
Utilizamos Lombok para reducir el código repetitivo en las clases de modelo y DTOs ya que crear a mano los métodos nos parecía innecesario. Aquellos pseudo-setters que hemos necesitado (por ejemplo, a una propiedad de tipo Collections añadir un elemento) los hemos implementado a mano pero la utilización de un plugin nos ha ahorrado gran cantidad de tiempo, sobre todo teniendo en cuenta pequeños cambios que hemos realizado sobre algunos modelos.
Podríamos haber investigado otros plugins similares pero consideramos que lombok funciona bien y lo conocemos ya.

## Refactorizaciones
A lo largo del desarrollo de la aplicación, se realizaron refactorizaciones para mejorar la estructura, legibilidad y mantenibilidad del código sin alterar su funcionalidad. Este apartado documenta los cambios implementados para optimizar el diseño del sistema y facilitar su capacidad de pruebas, explicando las decisiones tomadas, sus beneficios y las alternativas evaluadas. Las refactorizaciones aplicadas aseguran una base de código más robusta y flexible, alineada con principios de diseño orientado a objetos y buenas prácticas de programación.

### Manejo de promesas con async/await
Para mejorar la legibilidad y mantenibilidad del código, se implementó una refactorización que convierte el manejo de promesas mediante **then** y **catch** a una sintaxis basada en **async/await**. Esta refactorización permite que el flujo de ejecución sea más secuencial y fácil de seguir, asemejándose a la programación sincrónica, lo que facilita la comprensión del código para otros desarrolladores y reduce la posibilidad de errores. Además, el uso de bloques try/catch con async/await permite centralizar el manejo de errores en un solo lugar, eliminando la necesidad de múltiples bloques de captura de excepciones dispersos. Esta mejora hace que el código sea más robusto y sencillo de modificar, alineándose con buenas prácticas de diseño y manteniendo la coherencia en el tratamiento de operaciones asíncronas a lo largo de toda la aplicación.

### Entidad de turnos
Para optimizar la gestión de turnos y simplificar la estructura de la base de datos, se llevó a cabo una refactorización en la entidad Turnos. Inicialmente, los datos de los turnos se gestionaban a través de una tabla adicional, lo cual implicaba relaciones y consultas adicionales que complicaban el acceso y manipulación de esta información. La refactorización consistió en incluir los atributos de gestión de turnos directamente dentro de la entidad Turnos, eliminando la necesidad de una tabla intermedia. Esta modificación no solo reduce la complejidad de las consultas, sino que también mejora la eficiencia del acceso a los datos y facilita la lectura y mantenimiento del modelo. Así, el sistema queda simplificado y es más fácil de escalar o modificar en el futuro.

### Uso de DTOs para Optimizar las Respuestas
En métodos como “searchUsers” y “getFriends”, se usa “FriendDTO” para transformar “User” en un objeto de respuesta simplificado, probablemente para evitar la exposición de información sensible o innecesaria. La introducción de DTOs pudo haber sido una refactorización que redujo el acoplamiento y mejoró la seguridad y claridad de las respuestas del controlador.

### Join Private
Se introdujo la modificación de la visibilidad de las relaciones entre entidades, cambiando el acceso público a privado, lo que se conoce como "join private". Esta refactorización tiene como objetivo mejorar el encapsulamiento y el control sobre cómo se gestionan las relaciones entre objetos o entidades. Al hacer privadas las relaciones, como colecciones o atributos de las clases, se previene su manipulación directa desde fuera de la clase, asegurando que solo se acceda a ellas a través de métodos específicos de negocio. De esta manera, se mejora la integridad y seguridad de los datos, permitiendo que las modificaciones solo se realicen de forma controlada. Esta práctica también facilita el mantenimiento y la extensión del código, ya que las relaciones internas pueden ser gestionadas y actualizadas sin afectar a otras partes del sistema que no necesitan conocer su implementación.

### Entidad Epidemic Card
Con el fin de mejorar la gestión y administración de las cartas dentro del sistema, se ha realizado una refactorización en la jerarquía de clases asociada a las cartas del juego. En lugar de mantener un solo tipo de carta genérica, se ha introducido una nueva entidad llamada EpidemicCard. Esta entidad se especializa en representar las cartas que desencadenan eventos epidémicos dentro del juego, diferenciándose de las cartas comunes. Al agregar esta clase, se mejora la organización del código y la capacidad de expansión del sistema, permitiendo que las cartas de tipo Epidemic tengan su propio conjunto de atributos y comportamientos específicos, sin interferir con el manejo de las cartas estándar. Esto facilita la ampliación de nuevas mecánicas de juego en el futuro y simplifica la mantenibilidad del sistema al agrupar la lógica relacionada en una única clase especializada.

### Separación de GameService en dos módulos
Nuestra entidad Game es la misma mientras se juega que mientras se está esperando a jugadores y se inicia la partida. Al existir una gran cantidad de funcionalidades implementadas para un juego no empezado, que hemos denominado 'Lobby' decidimos separar el servicio de Game en dos servicios paralelos.
LobbyService se encargará de todas aquellas funcionalidades de interacción con un juego no empezado, como son unirse al lobby y salirse de este.
GameService, por otro lado, se encargará de todas aquellas funcionalidades propias de la partida, desde la inicialización de un juego hasta su fin.

### Creación de ActionService
Para la gestión de la acción de moverse se había creado un módulo de servicio dedicado a este. Decidimos convertir este MovementService a un servicio dedicado a cada una de las acciones de los personajes, moviendo estos métodos del servicio de personaje a este nuevo módulo refactorizado.
