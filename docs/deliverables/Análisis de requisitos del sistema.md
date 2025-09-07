# Documento de análisis de requisitos del sistema

# Objetivo del sistema:

El sistema tiene como objetivo ofrecer a los jugadores una experiencia inmersiva y atractiva para jugar al popular juego de mesa “PANDEMIC” en un entorno digital. Los jugadores podrán colaborar en tiempo real para detener la programación de enfermedades y lograr curas, replicando la dinámica y estrategia del juego original.

## Funcionalidades Principales:

### Registro y Autenticación de Usuarios
- Los usuarios podrán crear cuentas en la plataforma proporcionando información básica como nombre y contraseña.
- Los jugadores podrán iniciar sesión en su cuenta para acceder a sus partidas y progreso.

### Gestión de Partidas
- Los usuarios podrán crear nuevas partidas para jugar con amigos o usuarios que se unan a ellas.
- La plataforma permitirá a los jugadores unirse a partidas existentes a través de un código de invitación o un sistema de búsqueda.

### Interfaz de Juego
- Una interfaz gráfica que muestre el tablero de juego, los jugadores, las ciudades y las enfermedades en tiempo real.
- Elementos interactivos que permitan a los jugadores realizar acciones como moverse entre ciudades, curar enfermedades, crear curas y gestionar cartas.

### Manejo de Turnos
- El sistema gestionará automáticamente los turnos de los jugadores, mostrando en pantalla quién es el siguiente en jugar.
- Se implementarán alertas y mensajes de notificación para mantener a los jugadores informados sobre el estado del juego.

### Sistema de Cartas
- Implementación de un mazo de cartas de jugadores y cartas de infección.
- Cada jugador podrá robar cartas al inicio de su turno y gestionar sus manos de cartas de manera estratégica.

### Condiciones de Victoria y Derrota
- El sistema calculará las condiciones para que los jugadores ganen (erradicando las 3 enfermedades) o pierdan (epidemias o agotamiento de cartas o cubos de enfermedad), proporcionando retroalimentación instantánea.

### Chat en Tiempo Real
- Un sistema de chat integrado que permitirá a los jugadores comunicarse entre sí durante el juego, facilitando la coordinación de estrategias y decisiones.

## Arquitectura del Sistema

El sistema estará diseñado con una arquitectura cliente-servidor, donde el cliente será la interfaz web accesible a través de navegadores y el servidor gestionará la lógica del juego, la base de datos y la comunicación en tiempo real entre los jugadores.

### Frontend
- La interfaz se desarrollará utilizando tecnologías web modernas como HTML, CSS y JavaScript, dando a esta una experiencia de usuario fluida.

### Backend
- El backend se desarrollará utilizando SpringBoot y otros plug-ins como lombok para la simplificación del código.

## Tipos de Usuarios / Roles

1. **Administrador**:  
   El administrador tiene acceso total al sistema, pudiendo gestionar usuarios, partidas, y realizar tareas de mantenimiento como la moderación del chat o la creación de eventos especiales.

2. **Jugador Registrado**:  
   Un jugador registrado puede acceder a todas las funcionalidades del sistema, como crear partidas, unirse a juegos en progreso, y utilizar el chat de voz y texto para coordinar estrategias.

3. **Espectador**:  
   Un espectador puede observar partidas en tiempo real sin participar activamente. Ideal para usuarios que desean aprender las dinámicas del juego o simplemente disfrutar viendo partidas de otros.

4. **Jugador (en Partida)**:  
   Un jugador que participa en una partida activa. Puede realizar todas las acciones disponibles según las reglas del juego, como mover personajes, curar enfermedades, intercambiar cartas y crear curas.

---

# Historias de usuario

## 1. Gestión de perfiles

### H01 – Registro de un jugador
![Mockup de la historia 01](../mockups/h01.png)
Como usuario, quiero que el sistema me permita registrarme en la base de datos como jugador, para poder identificarme durante el juego y acceder a las funcionalidades de este.
#### Escenarios positivos:
##### H01+E1 Éxito al crear jugador
Dado un usuario con un par nombre de usuario y contraseña correctos como player25 y contraseña: player1, cuando el usuario rellene el formulario de registro, entonces el jugador quedará creado y podrá acceder a las funcionalidades del sistema.
#### Escenarios negativos:
##### H01-E2 Intento de registro con datos incorrectos
![Mockup de la historia 01](../mockups/h01-e2.png)
Dado un usuario que introduzca datos de registro como: nombre de usuario: “”, o deje el campo sin rellenar, el sistema rechazará la petición de registro del usuario y le avisará del campo de registro incorrecto

### H02 – Hacer login en el sistema
Como jugador, quiero que el sistema me permita autenticarme para poder crear o unirme a una partida.
![Mockup de la historia 02](../mockups/h02.png)
#### Escenarios positivos:
##### H02+E1 Éxito al hacer login
![Mockup de la historia 02](../mockups/h02-e1.png)
Dado un jugador con unas credenciales existentes en el sistema tales como: Nombre de usuario -> Player1, Contraseña -> player1, cuando trate de iniciar sesión introduciendo dichas credenciales en el formulario, el sistema aceptará la petición y el usuario habrá iniciado sesión correctamente.
#### Escenarios negativos:
![Mockup de la historia 02](../mockups/h02-e2.png)
##### H02-E2 Fallo por contraseña incorrecta
Existiendo en el sistema el par de credenciales existentes en el sistema tales como: Nombre de usuario -> Player1, Contraseña -> player1. Cuando se rellene el formulario introduciendo el nombre de usuario player1 y contraseña incorrecto1, el sistema denegará el inicio de sesión y notificará al usuario de que la contraseña introducida no es correcta al no coincidir con las almacenadas en el sistema.
##### H02-E3 Fallo por usuario incorrecto
Existiendo en el sistema el par de credenciales existentes en el sistema tales como: Nombre de usuario -> Player1, Contraseña -> player1. Cuando se rellene el formulario introduciendo el nombre de usuario incorrecto1 y contraseña player1, el sistema denegará el inicio de sesión y notificará al usuario de que no ha introducido un usuario correcto al no coincidir con las almacenadas en el sistema.

### H03 – Hacer logout del sistema
Como jugador quiero que el sistema me permita cerrar sesión para dejar de jugar o permitir a otro usuario iniciar sesión.
![Mockup de la historia 03](../mockups/h03.png)
#### Escenarios Positivos:
##### H03+E1 Éxito al hacer logout
Dado un jugador que previamente ha hecho login exitoso en el sistema como, por ejemplo: player1 con contraseña player1, decide dejar de jugar y hace logout, cerrando correctamente su sesión y volviendo a la página de inicio.

### H04 – Edición del perfil
Como jugador quiero poder editar mi perfil para mostrar información correcta y afín sobre mí.
![Mockup de la historia 04](../mockups/h04.png)
#### Escenarios Positivos:
##### H04+E1 - Edición exitosa del perfil
Dado un jugador autenticado player1 y unos valores correctos cuando se intente editar campos del perfil como nombre de usuario de player1 → winner1, entonces el sistema actualizará los datos del jugador.
#### Escenarios Negativos:
##### H04-E2 - Edición con valores incorrectos del perfil
Dado un jugador autenticado player1 y unos valores incorrectos cuando se intente editar campos del perfil como nombre de usuario de player1 → “”, entonces el sistema deberá impedir la actualización de este hasta que se le aporten datos válidos.

## 2. Módulo social

### H05 - Buscar jugadores
![Mockup de la historia 05](../mockups/h05.png)
Como jugador quiero tener acceso a una barra de búsqueda que me permita buscar a otros jugadores que no son amigos míos para poder mandarles una solicitud de amistad.
#### Escenarios positivos:
##### H05+E1 - Barra de búsqueda
![Mockup de la historia 05](../mockups/h06-e1.png)
  El sistema mostrará una vista de búsqueda completa con una barra de búsqueda con la que el usuario puede interaccionar. Al entrar en el módulo social, el player1 tendrá en la parte superior de la página una barra de búsqueda disponible.
##### H05+E2 - Jugadores sin vínculo existente
![Mockup de la historia 05](../mockups/h05-e1.png)
  El sistema mostrará a aquellos usuarios que coincidan con la búsqueda y no sean ya amigos del usuario registrado. Si player1, amigo de player2 y player3, introduce "player" en la barra de búsqueda, le aparecerá player4, el único usuario en el sistema que no es amigo suyo pero sí contiene "player" en el nombre de usuario.

### H06 - Gestionar amigos
Como jugador quiero poder acceder a una pestaña que me muestre a mis amigos desde la cual pueda eliminar mi vínculo de amistad.
#### Escenarios positivos:
##### H06+E1 - Acceder a la vista
![Mockup de la historia 06](../mockups/h06-e1.png)
  El sistema mostrará al usuario una vista de los amigos actuales. Si player1, amigo de player2 y player3, entra en el módulo social, este podrá ver en el apartado de amigos a estos dos usuarios.
##### H06+E2 - Eliminar amistad
![Mockup de la historia 06](../mockups/h06-e2.png)
![Mockup de la historia 06](../mockups/h06-e2.1.png)
  El sistema permitirá al usuario finiquitar una relación de amistad con otro jugador, registrando el cambio en su relación. Si player1 elimina su amistad con player2, dejará de aparecer en su vista y se eliminará la relación del sistema.
#### Escenarios negativos:
##### H06-E3 - Amistad no registrada
  El sistema responderá con un error cuando reciba una solicitud de finiquito de amistad cuando esta amistad no exista en el sistema. Si player1 intenta eliminar su relación con player2, que en este momento no existe, el sistema no lo permitirá.
##### H06-E4 - Jugador no existente
  El sistema responderá con un error cuando reciba una solicitud de finiquito de amistad cuando al menos uno de estos jugadores no exista en el sistema. Si el usuario player1 intenta eliminar su amistad con player0, usuario que no existe, el sistema no lo permitirá.

### H07 - Mandar solicitud de amistad
Como jugador, quiero poder mandarle a otro jugador una solicitud de amistad.
#### Escenarios Positivos:
##### H07+E1 - Solicitud exitosa
![Mockup de la historia 07](../mockups/h07-e1.0.png)
![Mockup de la historia 07](../mockups/h07-e1.png)
  Dado un usuario autenticado con rol de jugador, desde el módulo de amigos del sistema puede buscar a un jugador existente y mandarle una solicitud de amistad. Mediante la barra de búsqueda, el usuario player1, amigo de player3 pero no de player2, podrá mandarle a este último una solicitud de amistad, que se registrará correctamente en el sistema.
#### Escenarios Negativos:
##### H07-E2 - Usuario administrador
  Un usuario administrador no tendrá acceso al módulo social del sistema. Si el usuario admin1 intenta acceder al módulo social, el sistema no se lo permitirá.
##### H07-E3 - Jugador no existente
  Cuando el sistema reciba un envío de solicitud con un usuario no existente, ya sea el usuario que envíe o reciba la solicitud, saltará una excepción. Si el sistema registra una solicitud de amistad de player0 (no existente) a player1 (que sí existe), reconocerá la petición como errónea y saltará un error. 
##### H07-E4 - Solicitud a sí mismo
  El sistema mostrará un error si registra una solicitud de amistad de un usuario a sí mismo. Si el sistema registra una solicitud de amistad de player1 a player1, reconocerá la petición como errónea y saltará un error.
##### H07-E5 - Vínculo o solicitud existente
![Mockup de la historia 07](../mockups/h07-e5.1.png)
![Mockup de la historia 07](../mockups/h07-e5.2.png)
  El sistema responderá con un error si registra un envío de una solicitud entre dos jugadores que son ya amigos o esté pendiente de serlo. Si el sistema registra una solicitud de amistad de player3 a player1, relación que ya existe, reconocerá la petición como errónea y saltará un error.

### H08 - Responder a una solicitud de amistad
Como jugador, quiero poder interaccionar con una solicitud de amistad que he recibido y aceptarla o rechazarla.
#### Escenarios positivos:
##### H08+E1 - Aceptar solicitud
![Mockup de la historia 08](../mockups/h08-e1.png)
  Dado un usuario autenticado como jugador con una solicitud pendiente válida, el sistema permitirá al usuario aceptar la solicitud, estableciendo la relación entre los usuarios como 'amigos' en el sistema. Si el usuario player2 acepta la solicitud que ha recibido de player1, el sistema recogerá dicha información y establecerá el vínculo de amistad.
##### H08+E2 - Rechazar solicitud
![Mockup de la historia 08](../mockups/h08-e2.png)
  Dado un usuario autenticado como jugador con una solicitud pendiente válida, el sistema permitirá al usuario rechazar la solicitud. El sistema entonces guardará la solicitud como rechazada y no establecerá un vínculo de amistad entre los usuarios. Si el player2 en vez de aceptar la solicitud la rechazase, el sistema reconocería dicha respuesta y no establecería la amistad.
#### Escenarios negativos:
##### H08-E3 - Jugador no existente
  Saltará un error si el sistema recibe una respuesta a una solicitud de amistad entre dos jugadores y al menos uno de los dos usuarios no esté registrado en el sistema como jugador. Si el sistema re conociese que el jugador player0 no existente ha aceptado una solicitud de amistad del jugador player1, saltará un error.
##### H08-E4 - Solicitud no existente
  El sistema lanzará un error si recibe respuesta a una solicitud de amistad que no existe entre sus datos.
##### H08-E5 - Vínculo existente
  El sistema responderá con un error si recibe una respuesta a una solicitud entre dos jugadores que ya estaban registrados como amigos.

### H09 - Comprobar las solicitudes pendientes
Como jugador, quiero poder acceder a una pestaña donde pueda ver todas las solicitudes de amistad pendientes, tanto las que yo he recibido como las que he mandado.
#### Escenarios positivos:
##### H09+E1 - Ver solicitudes mandadas pendientes
![Mockup de la historia 09](../mockups/h09-e1.png)
  El sistema mostrará al usuario las solicitudes que ha mandado que todavía no han recibido respuesta. Existiendo una solicitud de amistad pendiente de player1 a player2, si este primero entra en el módulo social verá en el apartado de solicitudes enviadas pendientes la solicitud, junto con un botón que cancelaría la solicitud.
##### H09+E2 - Ver solicitudes recibidas pendientes
![Mockup de la historia 09](../mockups/h09-e2.png)
  El sistema mostrará al usuario las solicitudes que ha recibido a las que todavía no ha respondido. Existiendo una solicitud de amistad pendiente de player1 a player2, si este último entra en el módulo social verá en el apartado de solicitudes recibidas pendientes la solicitud, junto con botones para aceptar o rechazar la propuesta.
#### Escenarios negativos:
##### H09-E3 - Solicitudes de otros usuarios
  El sistema no podrá nunca mostrar las solicitudes mandadas o recibidas de un usuario diferente al autenticado. Existiendo una solicitud de amistad pendiente de player1 a player2, si player3 entra en el módulo social no le aparecerá la solicitud mencionada.

## 3. Partidas

### H10 – Crear una partida
Como jugador, quiero que el sistema me permita crear una partida para poder jugar.
![Mockup de la historia 10](../mockups/h10.png)
#### Escenarios positivos:
##### H10+E1 Éxito al crear partida
![Mockup de la historia 10](../mockups/h10-e1.png)
Dado que todos los jugadores de la sala estamos autenticados correctamente, y estamos en el rango de jugadores admitidos (2-4 jugadores), cuando se trate de crear la partida, el sistema aceptará la petición y la partida se creará correctamente.
Por ejemplo: el usuario player1 crea una partida pulsando el botón de crear partida esto lo lleva a un lobby a la espera de varios jugadores más los cuales pueden unirse usando el código de partida o accediendo a través del listado de partidas
#### Escenarios negativos:
##### H10-E2 Intento de crear partida con número de jugadores no admitidos
![Mockup de la historia 10](../mockups/h10-e2.png)
Dado que los jugadores dados de alta en el sistema somos un número inferior o superior a los admitidos en una partida, cuando el usuario trate de crear la partida, este rechazará la petición e informará al usuario de que el número de jugadores para esa partida no es correcto.
El player1 quiere jugar una partida con sus amigos, sin darse cuenta pulsa el botón de iniciar partida, pero está él solo, por tanto, es incapaz de empezar esa partida.

### H11 – Unirme a una partida
Como jugador, quiero ver el número de partidas que están pendientes de creación para poder unirme a ellas.
![Mockup de la historia 11](../mockups/h11.png)
#### Escenarios positivos:
##### H11+E1 Éxito al unirse a la sala
![Mockup de la historia 11](../mockups/h11-e1.png)
Dado que todavía no hay en número máximo de jugadores en la partida, el sistema acepta la petición del usuario y le deja unirse a la partida no iniciada.
Player25 ha visto que en el listado de partidas hay una partida disponible, por tanto, accede a esta para jugar.
##### H11+E2 Unirse por invitación
![Mockup de la historia 11](../mockups/h11-e2.png)
Dado que todavía no hay en número máximo de jugadores en la partida, el sistema acepta la invitación del usuario y le deja unirse a la partida no iniciada.
Player1, propietario de una partida, ha decidido invitar a su amigo player2 a una partida privada. Player2, recibe dicha inivitación y puede decidir si aceptarla o no.
#### Escenarios negativos:
##### H11-E3 Error al unirse por exceso de jugadores
Antes de que el usuario mandara una petición al sistema para unirse a una partida no empezada, la mandó otro usuario y ya se llenó el número máximo de jugadores permitidos por partida.
Cuando va a iniciar la partida el player25 se une a la partida, pero esta no le permite entrar en el lobby puesto que el número de jugadores ya era el máximo

### H12 - Invitar a un amigo a unirse a una partida
![Mockup de la historia 12](../mockups/h12.1.png)
![Mockup de la historia 12](../mockups/h12.2.png)
Como jugador propietario de una lobby privada quiero mandar una invitación a un amigo con un código alfanumérico que le permita unirse a la partida.
#### Escenarios positivos:
##### H12+E1 Solicitud válida
![Mockup de la historia 12](../mockups/h12-e1.1.png)
![Mockup de la historia 12](../mockups/h12-e1.2.png)
El sistema comprobará la validez de todos los datos de la petición (los usuarios, el vínculo y la partida) y si no hay ningún problema mandará la invitación, que el jugador invitado podrá ver en su interfaz. Siendo player1 y player2 amigos y player1 habiendo creado una partida, puede mandarle una invitación a la partida a player2.
#### Escenarios negativos:
##### H12-E2 Solicitud no válida
Si el sistema recibe una solicitud con algún valor incorrecto, lanzará un error y no se registrará la solicitud. Si player1 y player2 son amigos, player1 y player3 no lo son. Player1, que ha creado una partida, no podrá invitar a player3 a la partida. De igual forma, si player1 sin haber creado partida, no podrá invitar ni a player2 ni a player3.

### H13 – Iniciar una partida
Como usuario propietario de una lobby, quiero iniciar una partida y que esta se cree correctamente para poder jugar con el resto de jugadores.
#### Escenarios positivos:
##### H13+E1 Solicitud válida
![Mockup de la historia 13](../mockups/h13-e1.png)
  El sistema comprobará la validez de todos los datos de la petición (la lobby, el número de usuarios) y si no hay ningún problema inicializará la partida, cargando datos iniciales y renderizando las vistas del tablero, a las que redigirá a todos los usuarios pertenecientes. Estando player1 y player2 en un lobby, si el propietario de la lobby le da a 'Iniciar partida' los usuario serán redirigidos a la partida que se inicializará correctamente.
#### Escenarios negativos:
##### H13-E2 Solicitud no válida
  Si el sistema recibe una solicitud con algún valor incorrecto, lanzará un error y no se registrará la solicitud.

## 4. Juego

### H14 - Ver los virus de las ciudades y los peones de usuario
Como jugador quiero poder ver los virus que hay en cada ciudad y dónde estamos cada uno de los jugadores para poder jugar.
#### Escenarios positivos:
##### H14+E1 Vista a tiempo real del estado de la partida
![Mockup de la historia 14](../mockups/h13-e1.png)
El sistema mantendrá actualizadas las vistas del tablero, lo que incluye índices de infección y propagación, las vacunas descubiertas, las últimas cartas descartadas pero, sobre todo, la posición de los jugadores y los virus en cada ciudad. Estando en una partida correctamente configurada, player1 podrá ver visualmente cuales son los índices de infección y propagación, la posición de los peones, si hay cartas en los mazos y dónde hay viruses.

### H15 - Funcionamiento correcto de la partida
Como jugador quiero que el sistema funcione siguiendo el orden establecido de jugada, es decir, que el sistema sólo me deje ejecutar acciones en el estado de 'Acciones del jugador', que robe cartas de jugador en el estado de 'Mazo de jugador' y robe cartas de infección en el estado de 'Mazo de infección'.
#### Escenarios positivos:
##### H15+E1 Fase de acciones del jugador
![Mockup de la historia 15](../mockups/h15-e1.png)
El sistema debe registrar las acciones realizadas durante el turno de acciones, interpretando la solicitud y aplicando los efectos, sean cuales sean. Estando en una partida correctamente configurada, player1 podrá moverse mediante el tablero, eliminar cubos de enfermedad, crear vacunas, intercambiar cartas o cualquier otra acción específica del personaje. Por ejemplo, player1 que ha sido asignado el rol de 'Dispatcher' podrá, usando una acción, mover el peón de otro jugador. Si player2 hubiese sido asignado el rol de 'Medic', podrá, usando sólo una acción, eliminar todos los cubos de enfermedad de un mismo color presentes en una ciudad.
##### H15+E2 Fase de mazo del jugador
![Mockup de la historia 15](../mockups/h15-e2.png)
El sistema pasará automáticamente a la fase de robo de cartas del mazo de jugador, sacando las cartas apropiadas y aplicando sus efectos. Cuando player1 haya acabado sus acciones, el sistema avisará al jugador de que es hora de tomar cartas del mazo del jugador y el botón aparecerá.
##### H15+E3 Fase de mazo de infección
![Mockup de la historia 15](../mockups/h15-e3.png)
El sistema pasará automáticamente a la fase de robo de cartas del mazo de infección, sacando las cartas apropiadas y aplicando sus efectos. Cuando player1 haya acabado de tomar cartas de jugador, el sistema avisará al jugador de que es hora de tomar cartas del mazo de infección y el botón aparecerá.
##### H15+E4 Desbordamientos
![Mockup de la historia 15](../mockups/h15-e4.1.png)
![Mockup de la historia 15](../mockups/h15-e4.2.png)
Si el sistema reconoce que debe aplicar la rutina de desbordamiento, lo hará correctamente.
##### H15+E5 Finalización de la partida
![Mockup de la historia 15](../mockups/h15-e5.png)
El sistema reconocerá cuando se ha perdido o ganado una partida y se lo comunicará a los usuarios.
#### Escenarios negativos:
##### H15-E6 Acciones de un jugador no válido
Cuando el sistema registre una acción de un usuario de quien no es el turno, ignorará esta solicitud. Si en el turno de acciones de player2 player1 intenta, por ejemplo, crear una vacuna, el sistema le prohibirá la acción.
##### H15-E7 Acciones fuera de turno
Cuando el sistema registre una petición de acción cuando no es la fase de acciones, ignorará esta petición. Si mientras player2 está robando cartas, cualquier jugador, incluido player2, intenta, por ejemplo, eliminar un cubo de infección como acción, el sistema lo prohibirá.
##### H15-E8 Robo fuera de fase
Cuando el sistema registre una petición de robo de cartas, ya sea del mazo de jugador o de infección, cuando no está la fase adecuada, ignorará la petición. Si cuando es el turno de acciones de player2, este o cualquier otro jugador intenta robar cartas de cualquiera de los mazos, el sistema lo prohibirá.

### H16 – Movimiento a ciudad
Como jugador, quiero poder moverme a una ciudad distinta a la que me encuentro.
#### Escenarios positivos:
##### H16+E1 Movimiento realizado a ciudad adyacente
![Mockup de la historia 16](../mockups/h16-e1.1.png)
![Mockup de la historia 16](../mockups/h16-e1.2.png)
Dado que queda por lo menos una de las cuatro acciones disponibles en el turno del jugador y la ciudad era adyacente a la que se encontraba el jugador, se gasta una acción y se realiza el movimiento de manera exitosa.
##### H16+E2 Se posee la carta de la ciudad a la que me quiero mover
![Mockup de la historia 16](../mockups/h16-e2.1.png)
![Mockup de la historia 16](../mockups/h16-e2.2.png)
Dado que quedan acciones disponibles, aunque la ciudad no sea adyacente a la ciudad en la que estoy, poseo la carta de dicha ciudad. Por lo que puedo realizar el movimiento gastando una acción.
##### H16+E3 Poseo la carta de la ciudad en la que estoy
Dado que quedan acciones disponibles, aunque la ciudad no sea adyacente a la ciudad en la que estoy, poseo la carta de la ciudad en la que estoy. Por lo que puedo realizar el movimiento (a cualquier ciudad) gastando una acción.
##### H16+E4 Cualquier miembro del equipo posee la carta evento Airlift.
![Mockup de la historia 16](../mockups/h16-e4.png)
Dado que un jugador cualquiera posea la carta de Airlift, puede emplearla para mover a cualquier jugador a la ciudad que él quiera.
##### H16+E5 Personaje 'Dispatcher'
![Mockup de la historia 16](../mockups/h16-e5.png)
El personaje 'Dispatcher' puede mover a otro jugador a una ciudad vecina o a la ciudad de otro personaje.
#### Escenarios negativos:
##### H16-E6 No quedan acciones disponibles
Dado que el jugador ya ha gastado sus cuatro acciones, el sistema procede a la siguiente fase del turno sin realizar el movimiento.
##### H16-E7 No hay manera de llegar
El jugador tiene acciones disponibles, pero la ciudad a la que intenta moverse no es adyacente y tampoco dispone de la carta de dicha ciudad ni de la carta de la ciudad actual por lo que no se puede realizar el movimiento con una sola acción.
##### H16-E8 Está vigente la carta de crisis Planes Grounded.
Disponemos de los métodos necesarios para poder desplazarnos de una ciudad a otra, pero en la partida está vigente la carta de crisis Planes Grounded impidiendo los métodos de vuelo que consumen acciones.

### H17 – Eliminación de infección
Como jugador, quiero poder eliminar un cubo de infección de una ciudad (O todos los de un color en caso de ser el médico) de la ciudad en la que me encuentro.
#### Escenarios positivos:
##### H17+E1 Infección reducida en 1 cubo
![Mockup de la historia 17](../mockups/h17-e1.1.png)
![Mockup de la historia 17](../mockups/h17-e1.2.png)
Dado que el jugador no es el personaje del médico y se encuentra sobre una ciudad con 1 o varios cubos de infección teniendo al menos una acción disponible, gasta la acción en quitar un cubo del color que el jugador quiera de manera que dicha ciudad tiene un cubo de infección menos.
##### H17+E2 Cubos del mismo color quitados
![Mockup de la historia 17](../mockups/h17-e2.1.png)
![Mockup de la historia 17](../mockups/h17-e2.2.png)
Dado que el jugador tenía el rol médico, puede quitar todos los cubos de infección de el mismo color gastando una sola acción.
##### H17+E3 Quitar viruses con la vacuna descubierta
![Mockup de la historia 17](../mockups/h17-e3.1.png)
![Mockup de la historia 17](../mockups/h17-e3.2.png)
Dado que se había descubierto la vacuna correspondiente, puede quitar todos los cubos de infección de el mismo color gastando una sola acción.
##### H17+E4 Todos los cubos de un color quitados sin uso de acción
Dado que el jugador tenía el rol médico, y se posee la vacuna del color de una enfermedad, al gastar una acción para moverse a una ciudad que tenga uno o varios cubos de infección de el mismo color que la vacuna descubierta, se eliminan automáticamente dichos cubos.
#### Escenarios negativos:
##### H17-E5 No quedan acciones disponibles
Dado que el jugador ya ha gastado sus cuatro acciones, el sistema procede a la siguiente fase del turno sin reducir la infección.
##### H17-E6 La ciudad no está infectada
Se intenta gastar una acción en reducir la infección de la ciudad sobre la que se sitúa el jugador, pero al no haber cubos de infección, la acción no se consume ni hay efecto en la partida.
##### H17-E7 El personaje no está en la ciudad correspondiente
![Mockup de la historia 17](../mockups/h17-e7.png)
Se intenta, en el turno del personaje correspondiente, eliminar un cubo. Sin embargo no está en la misma ciudad por lo que no se permite.

### H18 – Creación de vacuna
Como jugador, quiero poder crear las vacunas de las enfermedades
![Mockup de la historia 18](../mockups/h18.png)
#### Escenarios positivos:
##### H18+E1 Creación exitosa de una vacuna
![Mockup de la historia 18](../mockups/h18-e1.png)
El jugador, poseía 4 cartas de juego de un mismo color, por lo que, en su turno, si está en Atlanta gasta 1 acción y crea la vacuna del color de dichas cartas. Por ejemplo, el jugador player1 tiene las cartas de Atlanta, Chicago, New York y Washington, y como está posicionado en Atlanta en su turno quedándole acciones disponibles, puede gastar una acción en crear la cura azul.
#### Escenarios negativos:
##### H18-E2 No se encuentra en Atlanta
![Mockup de la historia 18](../mockups/h18-e2.png)
El jugador tiene 4 cartas de un mismo color, pero al no estar en Atlanta no puede crear la vacuna hasta que se desplace a Atlanta, si no tiene suficientes acciones ni la carta de Atlanta ni la de su ciudad actual, no podrá crear la vacuna hasta turnos posteriores. Por ejemplo, player1 tiene las cartas de Atlanta, Chicago, New York y Washington y ninguna más de dicho color, pero no se ubica en Atlanta, podría usar la carta de Atlanta, pero al no tener más de ese color, ni la de su ciudad actual se queda sin la posibilidad de crear la vacuna en ese turno.
##### H18-E3 No tiene 4 cartas de un mismo color
![Mockup de la historia 18](../mockups/h18-e3.png)
El jugador, que está ubicado en Atlanta quiere crear una vacuna, pero al no tener el número necesario de cartas del color de esa vacuna, no puede gastar la acción en crearla hasta que las tenga. Por ejemplo, player1 tiene las cartas de Chicago, New York y Washington. Como se ubica en Atlanta, quiere crear la vacuna del color de dichas ciudades, pero como son 3 no 4 cartas se queda sin poder hacer la vacuna.
##### H18-E4 Ya estaba creada
El jugador, poseía 4 cartas de juego de un mismo color, y al ubicarse en Atlanta quiere crear la vacuna del color de dichas ciudades, pero ya estaba creada, por lo que no puede volver a crear una vacuna ya creada, así que no puede gastar una acción en eso. Por ejemplo, el jugador player1 tiene las cartas de Atlanta, Chicago, New York y Washington, y como está posicionado en Atlanta en su turno quedándole acciones disponibles, quiere gastar una acción en crear la cura azul, pero al estar ya creada la acción no se gasta y no tiene efecto en la vacuna existente.
##### H18-E5 No quedan acciones disponibles
El jugador cumple con todos los requisitos para crear la vacuna, pero se queda sin acciones cuando llega a Atlanta por cualquier motivo, así que tendrá que esperar al siguiente turno para poder crearla. Por ejemplo, el jugador player1 tiene las cartas de Atlanta, Chicago, New York y Washington, y como está posicionado en Atlanta en su turno quiere crear la vacuna, pero ya se ha quedado sin acciones, por lo que el sistema pasa a la siguiente fase del turno.

### H19 – Intercambio de cartas de ciudad del mazo
Como jugador, quiero poder intercambiar mis cartas de ciudad (las que sirven para la cura) con otro jugador que se encuentre en mi ciudad.
![Mockup de la historia 19](../mockups/h19.png)
#### Escenarios positivos:
##### H19+E1 Intercambio de la carta de ciudad en la que se ubican los jugadores
![Mockup de la historia 19](../mockups/h19-e1.png)
2 de los jugadores, se encuentran en la misma ciudad, ninguno tiene el rol de investigador, por lo que solo pueden intercambiar la carta de la ciudad en la que ubican si la tienen. Como uno de ellos la posee, entre los 2 están de acuerdo en hacer el intercambio, es decir dársela el uno al otro, y el jugador que la va a recibir tiene menos de 7 cartas en el mazo, se gasta una acción del turno del jugador en el que se esté realizando el intercambio y se realiza de manera exitosa. Por ejemplo, player1 y player2 están en Atlanta, es el turno de player1, le quedan acciones disponibles y tiene la carta de Atlanta, así que habla con player2, tiene 6 cartas en su mazo, y está de acuerdo en recibir la carta, se gasta una acción del turno de player1 y player2 recibe la carta de manera exitosa. (También podría haber sido que fuera player2 quien tuviera la carta y la quisiera player1, se puede perfectamente mientras se den las condiciones anteriores).
##### H19+E2 Uno de los 2 jugadores tiene el rol de investigador
Se aplican las mismas reglas que el anterior caso, salvo que como uno de ellos es el investigador puede dar o recibir cualquier carta de ciudad sin importar en cual se ubiquen los 2 jugadores, siempre que estén en la misma ciudad. Por ejemplo, player1 y player2 están en Atlanta, player2 es el investigador y tiene la carta de Chicago, como a player1 le interesa y están en el turno de player1 ambos en Atlanta teniendo player1 menos de 7 cartas, al llegar a un acuerdo player2 le da la carta a player1 gastando una acción del turno de player1.
#### Escenarios negativos:
##### H19-E3 Ninguno es investigador y no tienen la carta de la ciudad en la que están
![Mockup de la historia 19](../mockups/h19-e3.png)
Ambos jugadores están en la misma ciudad, no son el investigador ninguno de ellos, y no tienen la carta de dicha ciudad, el intercambio no se puede realizar y no se gasta acción. Por ejemplo, player1 y player2 están en Atlanta, pero no tienen carta de Atlanta y no tienen rol de investigador, por mucho que el resto de las condiciones se den, no se puede realizar el intercambio y no se gasta la acción del turno de player1 ya que estaban en su turno.
##### H19-E4 No llegan a un acuerdo
Ambos jugadores están en la misma ciudad y hay acciones disponibles del turno del jugador en el que están, si tienen la carta de la ciudad en la que están o alguno es investigador, durante la negociación, deciden que es mejor no hacer ningún intercambio, por lo que la acción no se gasta y el intercambio no se realiza. Por ejemplo, player1 y player2 están en Atlanta, y tienen la carta de Atlanta  o alguno es  el investigador, por mucho que el resto de las condiciones se den, al no llegar a un acuerdo, no se puede realizar el intercambio y no se gasta la acción del turno de player1 ya que estaban en su turno.
##### H19-E5 El que recibe la carta tiene 7 cartas en el mazo
![Mockup de la historia 19](../mockups/h19-e5.png)
Ambos jugadores están en la misma ciudad y hay acciones disponibles del turno del jugador en el que están, si tienen la carta de la ciudad en la que están o alguno es investigador, llegan a un acuerdo y si el jugador que va a recibir la carta ya tiene 7 cartas en el mazo. Puede o bien descartar una y hacer el intercambio, o no descartar y no hacer el intercambio. Por ejemplo, Por ejemplo, player1 y player2 están en Atlanta, y tienen la carta de Atlanta o alguno es el investigador, por mucho que el resto de las condiciones se den, si player2 que es el que va a recibir ya tiene 7, o descarta una, o no hace el intercambio.
##### H19-E6 Se intenta intercambiar una carta de evento
![Mockup de la historia 19](../mockups/h19-e6.png)
La carta que se intenta dar es de evento, lo cual no está permitido.

### H20 - Descartar cartas
![Mockup de la historia 20](../mockups/h20.png)
Como jugador quiero descartar una carta para no superar el máximo.
#### Escenarios positivos:
##### H20+E1 Descarte en el turno del personaje
El usuario podrá descartar cartas en su turno, sin que esto le quite una acción. Player1 ve que tiene que robar cartas de jugador y ve que le interesa descartarse una carta por si le toca una que le viene mejor, dandole al botón de descarte podrá seleccionar la carta y eliminarla de su mano.
#### Escenarios negativos:
##### H20-E2 Descarte al robar
Cuando un usuario vaya a recibir una carta pero ya tenga el máximo número de cartas, la carta nueva se descartará automáticamente. Si player1 tiene ya 6 cartas, el máximo por defecto, y tiene que robar cartas de jugador, se le pedirá al usuario que elija qué carta quiere descartar..

### H21 - Cartas de crisis
Como jugador quiero que el sistema reconozca una carta de crisis y aplique correctamente sus efectos.
#### Escenarios positivos:
##### H21+E1 Hot Spot
El sistema registrará la aparición de la carta Hot Spot, tomará la última carta del mazo de infección y añadirá 3 viruses a la ciudad indicada.
##### H21+E2 Logistics Failure
El sistema registrará la aparición de la carta Logistics Failure y ese turno robará el doble de cartas de infección.
##### H21+E3 Planes Grounded
El sistema registrará la aparición de la carta Planes Grounded y prohibirá el desplazamiento de cualquier personaje mediante el uso de cartas de ciudad hasta que otra carta de crisis aparezca. Esto no influye en las habilidades del jugador con rol 'Dispatcher' ni al usar la carta de evento 'Airlift'.
##### H21+E4 Limited Options
El sistema registrará la aparición de la carta Limited Options y reducirá el número máximo de cartas en mano de los jugadores, forzando el descarte si procede, hasta que otra carta de crisis aparezca.
##### H21+E5 Sanitation Failure
El sistema registrará la aparición de la carta Sanitation Failure y aumentará el índice de infección si este es estrictamente menor a 4.
##### H21+E6 Contamination
El sistema registrará la aparición de la carta Contamination y añadirá un virus a cada una de las ciudades vecinas a donde se encuentra un personaje aleatorio.
#### Escenarios negativos:
##### H21-E7 Existencia de la carta de crisis en la partida
Si el sistema no ha registrado la carta de crisis en la partida, saltará un error. Si en la partida 'Prueba1' con nivel 'Beginning', esto es, sin cartas de crisis, registra que tiene ha salido la carta de crisis, por ejemplo, 'Logistics Failure', saltará un error.
##### H21-E8 Carta ya descartada
No se aplicarán los efectos de una carta de crisis si ya estaba descartada. Si en la partida 'Prueba1' con nivel 'Heroic', esto es, con todas las cartas de crisis, registra que tiene ha salido la carta de crisis, por ejemplo, 'Logistics Failure' que ya ha sido descartada, saltará un error.

### H22 - Cartas de evento
Como jugador quiero que el sistema reconozca una carta de evento y aplique correctamente sus efectos.
#### Escenarios positivos:
##### H22+E1 Carta de evento usada correctamente
![Mockup de la historia 22](../mockups/h22-e1.1.png)
![Mockup de la historia 22](../mockups/h22-e1.2.png)
![Mockup de la historia 22](../mockups/h22-e1.3.png)
  El jugador, estando en su turno o no, decide jugar una de las cartas de evento que disponga en su mazo causando su correspondiente evento, al no estar en transcurso el efecto de una carta de infección, crisis o epidemia, se usa correctamente dicha carta y se descarta. Antes de robar una carta de infección el jugador player1 intenta usar la carta de evento 'Airlift', el sistema le permitirá realizar el evento y mover a un jugador.
#### Escenarios negativos:
##### H22-E2 Otra acción está transcurriendo
  El jugador, estando en su turno o no, decide jugar una de las cartas de evento que disponga en su mazo causando su correspondiente evento, pero al estar en acción la fase de robo de cartas de infección, el efecto de una carta de epidemia o de una carta de crisis, el jugador no puede jugar la carta de evento hasta que terminen dichas acciones. Si mientras se está robando una carta de cualquier mazo player1 intenta usar la carta de evento 'One Quiet Night', el sistema no interrumpirá el robo y no aplicará los efectos de la carta de evento.

### H23 - Cartas de epidemia
![Mockup de la historia 23](../mockups/h23.png)
Como jugador quiero que el sistema reconozca una carta de epidemia y aplique correctamente sus efectos.
#### Escenarios positivos:
##### H23+E1 Aparición de la carta de epidemia
![Mockup de la historia 23](../mockups/h23-e1.1.png)
![Mockup de la historia 23](../mockups/h23-e1.2.png)
Cuando el sistema reciba una petición válida de subrutina de epidemia, aplicará los efectos adecuados. Mientras player1 está robando del mazo del jugador, sale una carta de epidemia. El sistema, en orden, subirá el índice de infección, robará la carta al final del mazo de infección colocando 3 viruses en la ciudad indicada (aplicando el desbordamiento si procede) y recogerá el mazo de infección descartado, colocándolo barajado en lo alto de la baraja.
#### Escenarios negativos:
##### H23-E2 No cartas de epidemia restantes
Si el sistema registra que ya han salido todas las cartas de epidemia, saltará un error. En una partida 'Prueba1' sale una cuarta carta de epidemia. El sistema registrará que es un fallo y saltará un error.

## 5. Módulo estadístico

### H24 – Listado de logros

Como usuario, quiero poder ver el listado de mis logros conseguidos en el juego.
#### Escenarios positivos:
##### H24+E1 Éxito al solicitar los logros
![Mockup de la historia 24](../mockups/h24.png)
El usuario estaba autenticado como jugador y solicito al sistema su listado de logros, como su token estaba en vigor, el sistema aceptó la petición y le mostró sus logros conseguidos en el juego.
#### Escenarios negativos:
##### H24-E2 Fallo por no hacer login o expiración del token
El usuario no estaba autenticado o su token ha expirado, por lo que, al intentar lanzar la petición de recibir sus logros, el sistema la rechazó al no poder encontrar al usuario del que se solicitaron los logros, por tanto, le muestra una lista de los jugadores con más logros.

### H25 – Visualización del listado de partidas creadas y jugadas y estadísticas
Como jugador quiero que el sistema me permita ver el historial de partidas y las partidas que tengo en curso para registrar mi trayectoria como jugador.
#### Escenarios Positivos:
##### H25+E1 - Listado exitoso del historial de partidas
![Mockup de la historia 25](../mockups/h04.png)
Dado un jugador que ha iniciado sesión cuando quiera hacer un seguimiento de sus partidas, entonces se mostrará dicho listado con las partidas que tengo en curso en la parte superior. Por ejemplo, el jugador player1 ha hecho 4 partidas y al listar su historial sale una lista de longitud 4, siendo cada elemento una partida con la fecha, sus jugadores, tiempo jugado y el ganador de esta.
##### H25+E2 - Estadísticas de partidas
![Mockup de la historia 25](../mockups/h25-e2.png)
Entrando en el apartado de estadísticas de partida, un jugador podrá ver cómo es jugando.
##### H25+E3 - Estadísticas globales
![Mockup de la historia 25](../mockups/h25-e3.png)
Entrando en el apartado de estadísticas globales, un jugador podrá el ranking de los jugadores del sistema.

## 6. Administrador

### H26 – Listado de usuarios
Como administrador, quiero poder ver que jugadores existen en el sistema para poder llevar un seguimiento de la comunidad.
#### Escenarios positivos:
##### H26+E1 Listado exitoso de jugadores
![Mockup de la historia 01](../mockups/h26-e1.png)
Dado un administrador autenticado como admin1, cuando desee hacer un seguimiento de la comunidad de jugadores, se mostrará un listado de los jugadores.
#### Escenarios negativos:
##### H26-E2 Fallo por no hacer login o expiración del token
El administrador no estaba autenticado o su token ha expirado, por lo que, al intentar lanzar la petición de recibir el listado de jugadores el sistema la rechazó al no poder encontrar al administrador que solicitó el listado de la comunidad.

### H27 – Realizar operaciones sobre los usuarios
Como administrador, quiero poder crear, ver, editar y borrar los jugadores y su respectivo historial de partidas para gestionar a los usuarios del sistema.
#### Escenarios positivos:
##### H27+E1 Creación exitosa de un jugador
![Mockup de la historia 27](../mockups/h27-e1.png)
Dado un administrador autenticado, cuando desee crear un jugador con credenciales correctas, entonces se registrará dicho jugador sin permisos de administrador. Por ejemplo, admin1 decide crear al usuario de nombre Paco y contraseña paco02, el sistema deberá crear a dicho usuario.
##### H27+E2 Vista exitosa de un jugador
Dado un administrador autenticado, cuando desee examinar los datos e historial de un jugador, entonces se mostrarán sus estadísticas en una pantalla. Por ejemplo, admin1 decide ver al usuario Paco y el sistema muestra su número de victorias, partidas y tiempo jugado.
##### H27+E3 Edición exitosa de un jugador
![Mockup de la historia 27](../mockups/h27-e3.png)
Dado un administrador autenticado, cuando se quieran modificar los datos de un jugador existente con datos correctos, entonces el perfil de ese jugador quedará modificado sin acción de la persona que está siendo modificada. Por ejemplo, admin1 decide editar al usuario de nombre Paco y contraseña paco02 cambiándole el nombre de usuario por xXPacoXx.
##### H27+E4 Eliminación exitosa de un jugador
![Mockup de la historia 27](../mockups/h27-e4.png)
Dado un administrador autenticado, cuando se quiera eliminar un jugador existente, entonces el perfil de ese jugador quedará eliminado de la base de datos. Por ejemplo, admin1 decide eliminar al usuario de nombre xXPacoXx y contraseña paco02.
#### Escenarios negativos:
##### H27-E5 Intento de creación de jugador con datos incorrectos
![Mockup de la historia 27](../mockups/h27-e5.png)
Dado un administrador autenticado y unos datos incorrectos (vacíos o datos incompatibles con el campo a rellenar) cuando rellene el formulario de creación de jugador, entonces el sistema mostrará un mensaje de error y no creará al nuevo jugador. Por ejemplo, un administrador admin1 que trate de crear un jugador con una contraseña: “ ” y un nombre de usuario: paquito04, el sistema no creará el jugador.
##### H27-E6 Vista errónea de un jugador
Dado un administrador autenticado, cuando desee examinar los datos e historial de un jugador que no existe, entonces no se mostrarán sus estadísticas en una pantalla y además saltará un mensaje indicando la inexistencia de dicho jugador. Por ejemplo, a un administrador admin1 que trata de ver los datos de un jugador no existente como player80, se le mostrará un mensaje de error.
##### H27-E7 Edición fallida de un jugador
Dado un administrador autenticado, cuando se quieran modificar los datos de un jugador existente y no se use una información adecuada (cadenas vacías o datos incompatibles con el campo a rellenar), entonces el sistema impedirá la edición de dicho jugador. Por ejemplo, un administrador admin1 que trate de modificar el nombre de usuario de un jugador paco02 → “ ”, el sistema rechazará la edición.
##### H27-E8 Eliminación fallida de un jugador
Dado un administrador autenticado, cuando desee eliminar a un jugador que no existe en el sistema, entonces no se hará la operación y además saltará un mensaje indicando la inexistencia de dicho jugador. Por ejemplo, a un administrador admin1 que trata de borrar los datos de un jugador no existente como player80, se le mostrará un mensaje de error.

### H28 – Realizar operaciones sobre los logros
Como administrador, quiero poder crear, ver, editar y borrar los logros para animar a los jugadores a jugar con el objetivo de conseguir los logros.
#### Escenarios positivos:
##### H28+E1 Creación exitosa de un logro
![Mockup de la historia 28](../mockups/h28-e1.png)
Dado un administrador autenticado, cuando desee crear un logro descripción y condición de conseguir el logro correcto, entonces se registrará dicho logro. Por ejemplo, admin1 decide crear al logro de nombre viciado y condición ganar 5 partidas, el sistema deberá crear dicho logro.
##### H28+E2 Vista exitosa de los logros existentes
![Mockup de la historia 28](../mockups/h28-e2.png)
Dado un administrador autenticado, cuando desee examinar el listado de logros, entonces se mostrarán por pantalla. Por ejemplo, admin1 decide ver que logros existen por si luego quiere ver las características de uno de ellos para realizarle una operación.
##### H28+E3 Vista exitosa de un logro
Dado un administrador autenticado, cuando desee examinar los datos de un logro, entonces se mostrarán sus características en una pantalla. Por ejemplo, admin1 decide ver al logro viciado y el sistema muestra su descripción y manera de conseguirlo
##### H28+E4 Edición exitosa de un logro
![Mockup de la historia 28](../mockups/h28-e4.png)
Dado un administrador autenticado, cuando se quieran modificar los datos de un logro existente con datos correctos, el logro quedará modificado. Por ejemplo, admin1 decide editar al logro de nombre viciado cambiándole el nombre por maestro.
##### H28+E5 Eliminación exitosa de un logro
![Mockup de la historia 28](../mockups/h28-e5.png)
Dado un administrador autenticado, cuando se quiera eliminar un logro existente, entonces el logro quedará eliminado de la base de datos. Por ejemplo, admin1 decide eliminar el logro de nombre viciado.
#### Escenarios negativos:
##### H28-E6 Intento de creación de logro con datos incorrectos
Dado un administrador autenticado y unos datos incorrectos (vacíos o datos incompatibles con el campo a rellenar) cuando rellene el formulario de creación de logro, entonces el sistema mostrará un mensaje de error y no creará el nuevo logro. Por ejemplo, un administrador admin1 que trate de crear un logro con un nombre: viciado y descripción vacía, el sistema no creará el logro.
##### H28-E7 Vista errónea de un logro
Dado un administrador autenticado, cuando desee examinar los datos e historial de un logro que no existe, entonces no se mostrarán sus estadísticas en una pantalla y además saltará un mensaje indicando la inexistencia de dicho logro. Por ejemplo, a un administrador admin1 que trata de ver los datos de un logro no existente como viciado, se le mostrará un mensaje de error.
##### H28-E8 Edición fallida de un logro
Dado un administrador autenticado, cuando se quieran modificar los datos de un logro existente y no se use una información adecuada (cadenas vacías o datos incompatibles con el campo a rellenar), entonces el sistema impedirá la edición de dicho logro. Por ejemplo, un administrador admin1 que trate de modificar el logro viciado y ponerle descripción vacía, el sistema rechazará la edición.
##### H28-E9 Eliminación fallida de un logro
Dado un administrador autenticado, cuando desee eliminar a un logro que no existe en el sistema, entonces no se hará la operación y además saltará un mensaje indicando la inexistencia de dicho logro. Por ejemplo, a un administrador admin1 que trata de borrar los datos de un logro no existente como viciado, se le mostrará un mensaje de error.

### H29 – Visualización de partidas creadas y jugadas
![Mockup de la historia 29](../mockups/h29.png)
Como administrador quiero que el sistema me permita ver todas las partidas tanto en curso como realizadas (además del creador de la partida) y sus participantes para llevar un seguimiento y control de las partidas.
#### Escenarios Positivos:
##### H29+E1 Listado exitoso del historial de partidas y partidas en curso
![Mockup de la historia 29](../mockups/h29-e1.png)
Dado un administrador como admin1 que ha iniciado sesión cuando quiera hacer un seguimiento de las partidas del sistema, entonces se mostrará dicho listado y sus participantes además marcando quien es el creador de la partida con una etiqueta main, mostrando en la parte superior las partidas en curso y posteriormente las finalizadas. Por ejemplo, el sistema muestra que se han realizado 2 partidas el día 10/12/2024, una con 3 jugadores (player1, player2 y player3) y otra con 34(player1, player2, player3 y player4), todos existentes en el registro, la primera con una duración de 25min y la segunda con una duración de 45min, además se está realizando hoy en el momento de la consulta con 2 jugadores (player1y player2) que lleva una duración de 15min.
##### H29+E2 Listado vacío del historial de partidas y partidas en curso
![Mockup de la historia 29](../mockups/h29-e2.png)
Dado un administrador como admin1 que ha iniciado sesión cuando quiera hacer un seguimiento de las partidas del sistema y no se esté jugando ninguna, entonces se mostrará una lista vacía.

## 7. Otros

### H30 - Espectador de partidas
![Mockup de la historia 30](../mockups/h30.png)
Como jugador quiero poder ver partidas en curso para poder aprender de otros jugadores y disfrutar de la experiencia de juego.
#### Escenarios Positivos:
##### H30+E1 Visualización de partida en curso
![Mockup de la historia 30](../mockups/h30-e1.png)
Dado un usuario, autenticado o no en el sistema, cuando quiera ver una partida en curso, entonces el sistema le mostrará la partida en tiempo real. Por ejemplo, Player 1 quiere ver la partida en curso de player 2 y player 3, por lo que el sistema le muestra la partida en tiempo real.
#### Escenarios Negativos:
##### H30-E2 Partida no encontrada
Dado un usuario, autenticado o no en el sistema, cuando quiera ver una partida que no existe, entonces el sistema le mostrará un mensaje de error. Por ejemplo, Player 1 quiere ver una partida que al final no se creó, por lo que el sistema le muestra un mensaje de error.
##### H30-E3 Partida no disponible
Dado un usuario, autenticado o no en el sistema, cuando quiera ver una partida que no está en curso ni finalizada, entonces el sistema le mostrará un mensaje de error.
Por ejemplo, Player 1 quiere ver una partida que aún no ha sido creada, es decir todavía se encuentran los jugadores en el lobby, por lo que el sistema le muestra un mensaje de error.

---

# Reglas de Negocio
## Reglas del Juego
### 1. Inicio de la partida y reglas generales
#### R1 - Número de cubos de enfermedad
La suma de cubos de cada enfermedad en el tablero y fuera siempre es 16.

#### R2 - Orden del mazo de infección
El mazo de cartas de infección se ordena aleatoriamente

#### R3 - Brotes iniciales
Se cogen las tres primeras parejas de cartas del mazo de infección y se colocan, respectivamente, tres, dos y un cubo de enfermedad en cada pareja de ciudades indicadas.

#### R4 - Orden del mazo del jugador
Se ordena aleatoriamente el mazo del jugador sin incluir las cartas de epidemia ni crisis. Después de elegir el orden de juego se añadirán las cartas de crisis y epidemia.

#### R5 - Orden de juego
Cada jugador recibe aleatoriamente un arquetipo y dos cartas del mazo del jugador. El orden se establece de mayor a menor población de las cartas que los jugadores han recibido aleatoriamente.

#### R6 - Dificultad de juego
Se añaden las tres cartas de epidemia y, según la dificultad acordada por los jugadores al inicio de la partida, las seis de crisis. En concreto tenemos tres dificultades Primera Partida, Estándar y Heróica que añaden ninguna, tres o seis cartas de crisis respectivamente.

### 2. Mecánica del juego
#### R7 - Condiciones de victoria
El juego se gana inmediatamente al descubrirse las tres vacunas, no hará falta eliminar los cubos de enfermedad que queden en el tablero.

#### R8 - Condiciones de derrota
Existen tres posibles condiciones de derrota:
1. No quedan cartas en el mazo del jugador.
2. No quedan cubos de alguna enfermedad fuera del tablero.
3. El índice de brote ha llegado al máximo, en concreto, 5.

### 3. Progresión del juego y del turno
#### R9 - Progresión de la dificultad de la partida
El índice de propagación (la lista [2,2,3,4]) indica el número de cartas de enfermedad que se desvelarán al final del turno.

#### R10 - Turno del jugador
El turno se divide en:
1. Acciones del jugador.
2. Se roba del mazo del jugador: siempre dos cartas.
3. Se desvelan cartas del mazo de enfermedad: en función del indice de propagación.

### 4. El jugador: personajes y acciones
#### R11 - Acciones genéricas disponibles
Cada jugador puede realizar hasta 4 acciones por turno. Estas acciones son del tipo:
1. Movimiento:
   - Drive: el jugador se desplaza a una ciudad vecina de la que se encuentra.
   - Direct Flight: el jugador usa una carta de ciudad para desplazarse a dicha ciudad.
   - Charter Flight: el jugador usa la carta de la ciudad en la que se encuentra para moverse a cualquier ciudad.
2. Cura: elimina 1 cubo de enfermedad de la ciudad en la que se encuentra. Si la vacuna del color de la enfermedad se ha descubierto, elimina todos los cubos de esa enfermedad con una sola acción.
3. Comparte información: el jugador le da o recibe de otro jugador que se encuentra en la misma ciudad, la carta de esta ciudad.
4. Descubre vacuna: para descubrir vacuna el jugador debe tener cuatro cartas de ciudad del mismo color y encontrarse en Atlanta.

#### R12 - Personaje o Arquetipos
Existen 4 personajes diferenciados por sus habilidades especiales:
1. Generalista: este jugador tendrá 5 acciones por turno.
2. Coordinador: este jugador gana las dos siguientes acciones:
   - Mover el peón de otro jugador a una ciudad vecina a la que estaba.
   - Mover el peón de otro jugador a la ciudad de un tercer jugador.
3. Investigador: durante la acción de compartir información, el jugador puede dar (nunca recibir) cartas de ciudad en la que no se encuentra.
4. Médico: cuando el jugador realiza la acción de eliminar cubo de enfermedad siempre elimina todos los cubos de dicha enfermedad como acción única. Además, si la vacuna de una enfermedad ha sido descubierta, en la ciudad en la que se encuentra todos los cubos de esa enfermedad son eliminados automáticamente, sin contar como acción.

### 5. Mazos de cartas
#### R13 - Composición del mazo del jugador
El mazo del jugador tiene 24 cartas de ciudad, 8 de cada color; 4 cartas de evento, 3 cartas de epidemia y 0, 3 o 6 cartas de crisis.

#### R14 - Cartas de epidemia y crisis
Las cartas de epidemia y crisis deben estar repartidas por el mazo del jugador, es decir, sean n cartas de crisis en total, en cada tercio del mazo debe haber exactamente 1 carta de epidemia y n/3 cartas de crisis.

#### R15 - Descartes
Las cartas descartadas del mazo del jugador nunca se recuperan. Sin embargo, las cartas descartadas del mazo de enfemedad se recuperan cuando sale una carta de epidemia.

#### R16 - Robo de cartas de epidemia o crisis
Si cuando un jugador roba del mazo del jugador aparece una carta de crisis o epidemis, nunca roba otra para sustituila.

#### R17 - Composición del mazo de enfermedad
El mazo de enfermedad tiene 24 cartas dividida en 3 octetos por enfermedad.

### 6. Subrutina de epidemis y cartas de crisis
#### R18 - Jerarquía de cartas de epidemia y crisis
Si al robar del mazo del jugador salen una carta de epidemia y otra de crisis, se resuelve siempre la situación de crisis primero.

#### R19 - Subrutina de epidemia
La subrutina de epidemia se reparte en tres partes:
1. Se aumenta el índice de propagación actual de la partida.
2. Se coge la última carta del mazo de enfermedad y se colocan tres cubos de enfermedad adecuada en la ciudad indicada.
3. Los descartes del mazo de enfermedad son barajadas y colocadas en la parte superior del mazo de enfermedad.

#### R20 - Cartas de crisis
Existen 6 cartas de crisis diferenciadas, cada una con un efecto distinto:
1. Hot Spot: Se coge la última carta del mazo de cartas de infección y se colocan tres cubos de enfermedad en la ciudad indicada.
2. Logistics Failure: El paso de revelar cartas de infección ocurre dos veces en el turno actual. Si se utiliza la carta de evento One Quiet Night el paso de revelar cartas de infección ocurre una sola vez. 
3. Planes Grounded: Hasta que salga otra carta de crisis no es posible moverse haciendo uso de cartas de ciudad. Esta carta no afecta a las habilidades especiales del Coordinador ni a la carta de evento Airlift.
4. Limited Options: Hasta que salga otra carta de crisis el número máximo de cartas en mano se reduce a cinco.
5. Sanitation Failure: Se aumenta el contador de brote si este es estrictamente menor que cuatro.
6. Contamination: Se escoge un jugador al azar y las ciudades vecinas a este reciben un cubo de enfermedad del color de la ciudad en la que dicho jugador esté presente.

### 7. Brotes
#### R21 - Máximo de cubos
Una ciudad puede tener como máximo tres cubos de enfermedad sin importar el color de estos.

#### R22 - Subrutina de brote
Si una ciudad debe recibir un cubo de enfermedad pero ya tiene tres ocurre un brote:
1. Cada ciudad vecina recibe un cubo de enfermedad de la enfermedad que ha provocado el brote, no de la ciudad que ha provocado el brote ni de la ciudad que debe recibir el cubo.
2. El contador de brote aumenta en uno.
Es importante notar que cada ciudad sólo puede probocar un brote una vez por turno, impidiendo asi bucles infinitos.

### 8. Cartas de evento
#### R23 - Cartas de evento
Existen 4 cartas de evento únicas:
1. Borrowed Time: el jugador que use esta carta gana dos acciones en el turno en el que se use.
2. Airlift: se mueve a un jugador a elección a cualquier ciudad del mapa.
3. Remote Treatment: se eliminan dos cubos de enfermedad a elección del jugador que juega la carta.
4. One Quiet Night: se evita desvelar cartas del mazo de enfermedad. 

#### R24 - Uso de cartas de evento
Las cartas de evento pueden ser jugadas en cualquier momento salvo entre que una carta es desvelada y su resolución.

## Reglas de la aplicación
### 1. Coordinación y comunicación
#### R25 - Chat
Los jugadores deben tener acceso a un chat de equipo en tiempo real para coordinar estrategias de manera efectiva.

#### R26 - Visibilidad de roles y habilidades
El sistema debe permitir a los jugadores ver los roles y habilidades de los demás jugadores en cualquier momento durante la partida. 

### 2. Interfaz de usuario
#### R27 - Resumen de la partida
El jugador debe poder visualizar en todo momento un resumen del estado de las enfermedades en el tablero, la cantidad de cubos de enfermedad restantes y el progreso de las vacunas.

#### R28 - Retroalimentación
El sistema debe proporcionar retroalimentación visual y auditiva para indicar brotes, descubrimiento de curas y otras acciones importantes del juego.

### 3. Seguridad
#### R29 - Autenticación
Los jugadores deben autenticarse con una cuenta de usuario antes de poder acceder al juego.

#### R30 - Partidas en juego
Una vez una partida esté en juego, el sistema debe asegurarse de que estas no sean modificables por jugadores no participantes, entre otras, una vez una partida esté empezada, no puede unirse otro jugador aunque haya menos de 4 participantes.

### 4. Listado de partidas
#### R31 - Unirse a una partida
El jugador podrá unirse a una partida disponible en el listado de partidas disponibles o mediante un código de acceso.

#### R32 - Jugadores por partidas
Una partida podrá tener de 2 a 4 jugadores inclusive.

#### R33 - Partidas en juego
Las partidas en juego no se mostrarán públicamente en la interfaz de la aplicación a jugadores no participantes.

#### R34 - Excepciones para unirse a una partida
Si se diese que más de dos jugadores quieren unirse a una partida que con ellos superase el máximo y, de alguna manera, la solicitud se registrase en el mismo instante de tiempo, se escogería el jugador con menor id en la base de datos.
