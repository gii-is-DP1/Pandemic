STORY| FEATURE                                                                                                        | EPIC                                |PASSED|SKIPPED|FAILED|BROKEN|UNKNOWN
-----|----------------------------------------------------------------------------------------------------------------|-------------------------------------|------|-------|------|------|-------
H01, as a new user I want to create an account|Auth Service Tests|Authorities Management|2|0|0|0|0
H03, as a player I want to be able to logout, leaving the lobby where I was so I don´t disturb other players if I don´t want to play or remove the lobby if I was the only player|Game Service|Game Management|4|0|0|0|0
H05, as a player I want to remove my friends|Friend Request Service|Friends Management|1|0|0|0|0
H05, as a player I want to remove my friends|Friend Request End to End Tests|Friends Management|4|0|0|0|0
H05, as a player I want to see my friends in the game|Friend Request Service|Friends Management|2|0|0|0|0
H06, as a player I want to send a friend request to another player so I can add them to my friends list|Friend Request End to End Tests|Friends Management|7|0|0|0|0
H06, as a player I want to send a friend request to another player so I can add them to my friends list|Friend Request Service|Friends Management|8|0|0|0|0
H07, as a player I want to answer a pending friend request|Friend Request Service|Friends Management|10|0|0|0|0
H07, as a player I want to answer a pending friend request|Friend Request End to End Tests|Friends Management|13|0|0|0|0
H08, as a player I want to see my pending friend requests|Friend Request Service|Friends Management|4|0|0|0|0
H08, as a player I want to see my pending friend requests|Friend Request Repository|Friends Management|3|0|0|0|0
H08, as a player I want to see my pending friend requests|Friend Request End to End Tests|Friends Management|2|0|0|0|0
H09, as a player I want to be able to create a new lobby so I can play with other players|Game End to End Tests|Game Management|2|0|0|0|0
H09, as a player I want to be able to create a new lobby so I can play with other players|Game Service|Game Management|2|0|0|0|0
H10, as a player I want to be able to join a lobby so I can play with other players|Game Service|Game Management|6|0|0|0|0
H10, as a player I want to be able to join a lobby so I can play with other players|Game End to End Tests|Game Management|6|0|0|0|0
H10, as a player I want to be able to: 1. See the list of public lobbies so I can join one. 2. Join a private lobby using a code. 3. List the games in progress of my friends so I can spectate them. 4. See my finished games so I can view the result.|Game Repository|Game Management|13|0|0|0|0
H10, as a player I want to be able to: 1. See the list of public lobbies so I can join one. 2. Join a private lobby using a code. 3. List the games in progress of my friends so I can spectate them. 4. See my finished games so I can view the result.|Game Service|Game Management|3|0|0|0|0
H11, as a player I want to be able to leave a lobby so I don´t disturb other players if I don´t want to play or remove the lobby if I was the only player|Game End to End Tests|Game Management|5|0|0|0|0
H11, as a player I want to be able to leave a lobby so I don´t disturb other players if I don´t want to play or remove the lobby if I was the only player|Game Service|Game Management|7|0|0|0|0
H13, as the creator of a lobby I want to be able to initialize a game so I can start playing|Character Service|Game Management|7|0|0|0|0
H13, as the creator of a lobby I want to be able to initialize a game so I can start playing|City Service|Game Management|14|0|0|0|0
H13, as the creator of a lobby I want to be able to initialize a game so I can start playing|Ability Service|Game Management|4|0|0|0|0
H13, as the creator of a lobby I want to be able to initialize a game so I can start playing|Game Service|Game Management|7|0|0|0|0
H14, as a player I want the cities to initialize with the correct connections and find them so I can play the game.|City Repository|Game Management|4|0|0|0|0
H14, as a player I want the cities to initialize with the correct viruses and find them so I can play the game.|City Virus Repository|Game Management|4|0|0|0|0
H14, as a player I want the game to assign abilities to a character, so I can play.|Ability Repository|Game Management|2|0|0|0|0
H14, as a player I want the game to assign characters to a game, assign one to me and find them so I can play.|Character Repository|Game Management|3|0|0|0|0
H14, as a player I want the game to assign viruses to a game, so I can play.|Virus Repository|Game Management|3|0|0|0|0
H14, as a player I want the game to steal player deck cards when necessary|Card Service|Game Management|5|0|0|0|0
H14, as a player I want to see the infection cubes of a city so that the game state reflects the infection correctly|City Virus Service|Game Management|4|0|0|0|0
H14, as the creator of a lobby I want to be able to initialize a game so I can start playing|Card Service|Game Management|20|0|0|0|0
H14, as the creator of a lobby I want to be able to initialize a game so I can start playing|Virus Service|Game Management|3|0|0|0|0
H14, as the creator of a lobby I want to be able to initialize a game so I can start playing|Game Service|Game Management|5|0|0|0|0
H14, as the creator of a lobby I want to be able to initialize a game so I can start playing|City Virus Service|Game Management|3|0|0|0|0
H15, as a player I want the game to steal infection cards when necessary|Card Service|Game Management|7|0|0|0|0
H16, as a player I want to be able to move around the board|Action Service|Game Management|6|0|0|0|0
H16, as a player I want to be able to move around the board|City Service|Game Management|3|0|0|0|0
H16, as a player I want to be able to move around the board|Action End-to-End Tests|Game Management|7|0|0|0|0
H17, as a player I want to remove infection cubes from a city|Action End-to-End Tests|Game Management|3|0|0|0|0
H17, as a player I want to remove infection cubes from a city|City Virus Service|Game Management|1|0|0|0|0
H17, as a player I want to remove infection cubes from a city|Action Service|Game Management|3|0|0|0|0
H18, as a player I want to be able to make a vaccine if I have the necessary resources|Character Service|Game Management|6|0|0|0|0
H18, as a player I want to be able to make a vaccine if I have the necessary resources|Action Service|Game Management|7|0|0|0|0
H19, as a player I want to be able to exchange cards with other players|Action Service|Game Management|7|0|0|0|0
H20, as a player I want to be able to discard cards|Character Service|Game Management|5|0|0|0|0
H20, as a player I want to be able to discard cards|Action Service|Game Management|5|0|0|0|0
H22, as a player I want the game correctly identify and execute a crisis|Card Service|Game Management|7|0|0|0|0
H22, as a player I want the game to correctly identify and execute an event|Action End-to-End Tests|Game Management|12|0|0|0|0
H22, as a player I want the game to correctly identify and execute an event|Action Service|Game Management|20|0|0|0|0
H22, as a player I want the game to correctly identify and execute an event|Move City Request Service|Game Management|2|0|0|0|0
H22, as a player I want the game to correctly identify and execute an event|MoveCityRequest End-to-End Tests|Game Management|2|0|0|0|0
H22, as a player I want the game to correctly identify and execute an event|Move City Request Repository|Game Management|1|0|0|0|0
H23, as a player I want the game to make the 3 phases of a epidemic card when stolen|Card Service|Game Management|4|0|0|0|0
H24, as a player I want the game to keep track of my statistics so that I can see my progress|Statistics Repository|Statistics Management|3|0|0|0|0
H24, as a player I want the game to keep track of my statistics so that I can see my progress|Statistics Controller|Statistics Management|2|0|0|0|0
H24, as a player I want the game to keep track of my statistics so that I can see my progress|Statistics Service|Statistics Management|17|0|0|0|0
H26, as an admin I want the game to find and manage the authorities|Authorities Service Tests|Authorities Management|4|0|0|0|0
H26, as an admin I want the system to find users and let them and me see their profile and update it or delete it|User Service|User Management|12|0|0|0|0

