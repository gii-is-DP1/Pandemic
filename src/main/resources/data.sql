-- One admin user, named admin1 with passwor 4dm1n and authority admin
INSERT INTO authorities(id,authority) VALUES (1,'ADMIN');
INSERT INTO Statistics (
    id, total_matches, win_matches_average, left_matches_average,
    times_moved_neighbouring_city, times_direct_flight, times_charter_flight,
    viruses_removed, city_cards_played, event_cards_played,
    infections_card_drawn, crisis_card_drawn, epidemic_card_drawn,
    city_card_drawn, event_card_drawn, vaccines_discovered,
    cards_discarded, cards_exchanged, total_minutes_played,
    first_turns, last_turns, players_moved,
    average_times_medic, average_times_researcher,
    average_times_generalist, average_times_dispatcher,
    difficulty_most_played
) VALUES
      (1, 1, '1.0', 0.0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0.0, 0.0, 0.0, 0.0, NULL),
      (2, 1, '1.0', 0.0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0.0, 0.0, 0.0, 0.0, NULL),
      (3, 1, '1.0', 0.0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0.0, 0.0, 0.0, 0.0, NULL),
      (4, 1, '1.0', 0.0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0.0, 0.0, 0.0, 0.0, NULL),
      (5, 1, '0.0', 0.0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0.0, 0.0, 0.0, 0.0, NULL),
      (6, 1, '0.0', 0.0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0.0, 0.0, 0.0, 0.0, NULL),
      (7, 1, '0.0', 0.0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0.0, 0.0, 0.0, 0.0, NULL),
      (8, 1, '0.0', 0.0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0.0, 0.0, 0.0, 0.0, NULL),
      (9, 0, '0.0', 0.0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0.0, 0.0, 0.0, 0.0, NULL),
      (10, 0, '0.0', 0.0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0.0, 0.0, 0.0, 0.0, NULL),
      (11, 0, '0.0', 0.0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0.0, 0.0, 0.0, 0.0, NULL),
      (12, 0, '0.0', 0.0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0.0, 0.0, 0.0, 0.0, NULL),
      (13, 0, '0.0', 0.0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0.0, 0.0, 0.0, 0.0, NULL),
      (14, 0, '0.0', 0.0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0.0, 0.0, 0.0, 0.0, NULL),
      (15, 0, '0.0', 0.0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0.0, 0.0, 0.0, 0.0, NULL),
      (16, 0, '0.0', 0.0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0.0, 0.0, 0.0, 0.0, NULL);
INSERT INTO appusers(id,username,password,authority, login_count, has_seen_new_achievement) VALUES (1,'admin1','$2a$10$nMmTWAhPTqXqLDJTag3prumFrAJpsYtroxf0ojesFYq0k4PmcbWUS',1,0,true);

-- Ten player users, named player1 with passwor 0wn3r
INSERT INTO authorities(id,authority) VALUES (2,'PLAYER');
INSERT INTO appusers(id,username,password,authority,login_count, statistics_id,has_seen_new_achievement) VALUES (2,'player1','$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e',2,0,1,true);
INSERT INTO appusers(id,username,password,authority,login_count,statistics_id,has_seen_new_achievement) VALUES (3,'player2','$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e',2,0,2,true);
INSERT INTO appusers(id,username,password,authority,login_count,statistics_id,has_seen_new_achievement) VALUES (4,'player3','$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e',2,0,3,true);
INSERT INTO appusers(id,username,password,authority,login_count,statistics_id,has_seen_new_achievement) VALUES (5,'player4','$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e',2,3,4,true);
INSERT INTO appusers(id,username,password,authority,login_count,statistics_id,has_seen_new_achievement) VALUES (6,'player5','$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e',2,0,5,true);
INSERT INTO appusers(id,username,password,authority,login_count,statistics_id,has_seen_new_achievement) VALUES (7,'player6','$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e',2,0,6,true);
INSERT INTO appusers(id,username,password,authority,login_count,statistics_id,has_seen_new_achievement) VALUES (8,'player7','$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e',2,0,7,true);
INSERT INTO appusers(id,username,password,authority,login_count,statistics_id,has_seen_new_achievement) VALUES (9,'player8','$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e',2,0,8,true);
INSERT INTO appusers(id,username,password,authority,login_count,statistics_id,has_seen_new_achievement) VALUES (10,'player9','$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e',2,0,9,true);
INSERT INTO appusers(id,username,password,authority,login_count,statistics_id,has_seen_new_achievement) VALUES (11,'player10','$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e',2,0,10,true);
INSERT INTO appusers(id,username,password,authority,login_count,statistics_id,has_seen_new_achievement) VALUES (12,'VGL6718','$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e',2,0,11,true);
INSERT INTO appusers(id,username,password,authority,login_count,statistics_id,has_seen_new_achievement) VALUES (13,'samtambal','$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e',2,0,12,true);
INSERT INTO appusers(id,username,password,authority,login_count,statistics_id,has_seen_new_achievement) VALUES (14,'albramvar1','$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e',2,0,13,true);
INSERT INTO appusers(id,username,password,authority,login_count,statistics_id,has_seen_new_achievement) VALUES (15,'NFH7929','$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e',2,0,14,true);
INSERT INTO appusers(id,username,password,authority,login_count,statistics_id,has_seen_new_achievement) VALUES (16,'manlavcor','$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e',2,0,15,true);
INSERT INTO appusers(id,username,password,authority,login_count,statistics_id,has_seen_new_achievement) VALUES (17,'manbuzmun','$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e',2,0,16,true);
-- Insert friend requests
INSERT INTO friend_requests(id,sender_id, receiver_id, status) VALUES (1, 16, 17,'ACCEPTED'),
                                                                     (2,16,14,'ACCEPTED');
-- Insert friends
INSERT INTO user_friends(user_id, friend_id) VALUES (16, 17),
                                                  (16, 14),
                                                    (17, 16),
                                                    (14, 16);
INSERT INTO achievement(id,name,description,threshold,badge_image,metric) VALUES (1,'Experiencia basica','Si juegas 10 partidas o mas',10.0,'https://cdn-icons-png.flaticon.com/512/5243/5243423.png','GAMES_PLAYED');
INSERT INTO achievement(id,name,description,threshold,badge_image,metric) VALUES (2,'Explorador','Si juegas 25 partidas o mas',25.0,'https://cdn-icons-png.flaticon.com/512/603/603855.png','GAMES_PLAYED');
INSERT INTO achievement(id,name,description,threshold,metric) VALUES (3,'Experto','Si ganas 20 partidas o mas',20.0,'VICTORIES');
INSERT INTO achievement(id, name, description, threshold, badge_image, metric) VALUES (4, 'Bienvenido', 'Logueate en el juego por primera vez', 1.0, 'https://cdn-icons-png.flaticon.com/512/847/847969.png', 'LOGIN_COUNT');
INSERT INTO achievement(id,name,description,threshold,badge_image,metric) VALUES (5, 'Ingeniero de la Salud', 'Descubre 5 vacunas', 5.0,'/resources/images/achievements/vacuna.png', 'VACCINES_MADE');
INSERT INTO achievement(id,name,description,threshold,badge_image,metric) VALUES (6, 'Erradicador de Epidemias', 'Elimina 10 viruses', 10.0,'/resources/images/achievements/virus.png', 'VIRUSES_REMOVED');
INSERT INTO achievement(id,name,description,threshold,badge_image,metric) VALUES (7, 'Sobrevolando el Problema', 'Vuela 15 veces', 15.0,'/resources/images/achievements/avion.png', 'TIMES_FLIGHTED');
INSERT INTO achievement(id,name,description,threshold,badge_image,metric) VALUES (8, 'Paso a Paso', 'Muevete 15 veces a ciudades vecinas', 15.0,'/resources/images/achievements/ciudades_vecinas.png', 'TIMES_MOVED_NEIGHBOUR');

-- Inserts iniciales ciudades
-- Insertar Ciudades
INSERT INTO Cities(id, name)
VALUES
    (1, 'Tegucigalpa'),
    (2, 'Mexico City'),
    (3, 'Guadalajara'),
    (4, 'Monterrey'),
    (5, 'New Orleans'),
    (6, 'Miami'),
    (7, 'Havana'),
    (8, 'Santo Domingo'),
    (9, 'Atlanta'),
    (10, 'Indianapolis'),
    (11, 'Chicago'),
    (12, 'Toronto'),
    (13, 'Montreal'),
    (14, 'Boston'),
    (15, 'New York'),
    (16, 'Washington'),
    (17, 'Minneapolis'),
    (18, 'Calgary'),
    (19, 'Seattle'),
    (20, 'San Francisco'),
    (21, 'Los Angeles'),
    (22, 'Phoenix'),
    (23, 'Dallas'),
    (24, 'Denver');


-- Inserts conexiones entre ciudades
INSERT INTO City_Connections(city_Id,connected_City_Id) VALUES (1,2), (1,7),
                                                               (2,1),(2,3),(2,4),(2,7),
                                                               (3,2),(3,4),(3,21),
                                                               (4,2),(4,3),(4,5),(4,22),
                                                               (5,4),(5,6),(5,23),
                                                               (6,7),(6,5),(6,9),
                                                               (7,1),(7,2),(7,8),(7,6),
                                                               (8,7),
                                                               (9,6),(9,23),(9,10),(9,16),
                                                               (10,9),(10,23),(10,11),
                                                               (11,16),(11,12),(11,17),(11,10),
                                                               (12,11),(12,15),(12,13),
                                                               (13,12),(13,15),(13,14),
                                                               (14,13),(14,15),
                                                               (15,13),(15,14),(15,16),(15,12),
                                                               (16,11),(16,15),(16,9),
                                                               (17,11),(17,24),(17,18),
                                                               (18,17),(18,24),(18,19),
                                                               (19,18),(19,20),
                                                               (20,19),(20,24),(20,21),
                                                               (21,3),(21,22),(21,20),
                                                               (22,24),(22,21),(22,23),(22,4),
                                                               (23,9),(23,10),(23,22),(23,5),
                                                               (24,22),(24,20),(24,18),(24,17);

-- Inserts de personajes
INSERT INTO Characters(id,name, character_Image, actions_Image, is_selected_to_exchange) VALUES (1,'Generalist', '/resources/images/cards/characterCards/Generalist.jpg', '/resources/images/cards/Actions.jpg',false),
                                                                    (2,'Researcher', '/resources/images/cards/characterCards/Researcher.jpg', '/resources/images/cards/Actions.jpg',false),
                                                                    (3,'Medic', '/resources/images/cards/characterCards/Medic.jpg', '/resources/images/cards/Actions.jpg',false),
                                                                    (4,'Dispatcher', '/resources/images/cards/characterCards/Dispatcher.jpg', '/resources/images/cards/Actions.jpg',false);

-- Inserts de habilidades
INSERT INTO Abilities(id,cost,description,character_id) VALUES (1,true,'The player has 5 actions per turn',1),
                                                               (2,true,'The player can give any city card if he has it to another player in the same city',2),
                                                               (3,true,'The player can remove all infections cubes of the same color in the city the player is ubicated',3),
                                                               (4,false,'If the vaccine of an illness is discovered the player will automatically remove the infection  cubes of that illness of the city he is ubicated in',3),
                                                               (5,true,'The player can move another player to one of the others player neighbouring city',4),
                                                               (6,true,'The player can move another player to a thirds player city',4);

-- Inserts infection cards
INSERT INTO Card (id,image,back,discarded,infection_Colour,name_City,card_type) VALUES (1,'/resources/images/cards/infectionCards/Atlanta.jpg','/resources/images/cards/Back_infection.jpg',false,'BLUE','Atlanta','Infection'),
                                                                                       (2,'/resources/images/cards/infectionCards/Boston.jpg','/resources/images/cards/Back_infection.jpg',false,'BLUE','Boston','Infection'),
                                                                                       (3,'/resources/images/cards/infectionCards/Calgary.jpg','/resources/images/cards/Back_infection.jpg',false,'RED','Calgary','Infection'),
                                                                                       (4,'/resources/images/cards/infectionCards/Chicago.jpg','/resources/images/cards/Back_infection.jpg',false,'BLUE','Chicago','Infection'),
                                                                                       (5,'/resources/images/cards/infectionCards/Dallas.jpg','/resources/images/cards/Back_infection.jpg',false,'RED','Dallas','Infection'),
                                                                                       (6,'/resources/images/cards/infectionCards/Denver.jpg','/resources/images/cards/Back_infection.jpg',false,'RED','Denver','Infection'),
                                                                                       (7,'/resources/images/cards/infectionCards/Guadalajara.jpg','/resources/images/cards/Back_infection.jpg',false,'YELLOW','Guadalajara','Infection'),
                                                                                       (8,'/resources/images/cards/infectionCards/Havana.jpg','/resources/images/cards/Back_infection.jpg',false,'YELLOW','Havana','Infection'),
                                                                                       (9,'/resources/images/cards/infectionCards/Indianapolis.jpg','/resources/images/cards/Back_infection.jpg',false,'BLUE','Indianapolis','Infection'),
                                                                                       (10,'/resources/images/cards/infectionCards/Los Angeles.jpg','/resources/images/cards/Back_infection.jpg',false,'RED','Los Angeles','Infection'),
                                                                                       (11,'/resources/images/cards/infectionCards/Mexico City.jpg','/resources/images/cards/Back_infection.jpg',false,'YELLOW','Mexico City','Infection'),
                                                                                       (12,'/resources/images/cards/infectionCards/Miami.jpg','/resources/images/cards/Back_infection.jpg',false,'YELLOW','Miami','Infection'),
                                                                                       (13,'/resources/images/cards/infectionCards/Minneapolis.jpg','/resources/images/cards/Back_infection.jpg',false,'RED','Minneapolis','Infection'),
                                                                                       (14,'/resources/images/cards/infectionCards/Monterrey.jpg','/resources/images/cards/Back_infection.jpg',false,'YELLOW','Monterrey','Infection'),
                                                                                       (15,'/resources/images/cards/infectionCards/Montreal.jpg','/resources/images/cards/Back_infection.jpg',false,'BLUE','Montreal','Infection'),
                                                                                       (16,'/resources/images/cards/infectionCards/New Orleans.jpg','/resources/images/cards/Back_infection.jpg',false,'YELLOW','New Orleans','Infection'),
                                                                                       (17,'/resources/images/cards/infectionCards/New York.jpg','/resources/images/cards/Back_infection.jpg',false,'BLUE','New York','Infection'),
                                                                                       (18,'/resources/images/cards/infectionCards/Phoenix.jpg','/resources/images/cards/Back_infection.jpg',false,'RED','Phoenix','Infection'),
                                                                                       (19,'/resources/images/cards/infectionCards/San Francisco.jpg','/resources/images/cards/Back_infection.jpg',false,'RED','San Francisco','Infection'),
                                                                                       (20,'/resources/images/cards/infectionCards/Santo Domingo.jpg','/resources/images/cards/Back_infection.jpg',false,'YELLOW','Santo Domingo','Infection'),
                                                                                       (21,'/resources/images/cards/infectionCards/Seattle.jpg','/resources/images/cards/Back_infection.jpg',false,'RED','Seattle','Infection'),
                                                                                       (22,'/resources/images/cards/infectionCards/Tegucigalpa.jpg','/resources/images/cards/Back_infection.jpg',false,'YELLOW ','Tegucigalpa','Infection'),
                                                                                       (23,'/resources/images/cards/infectionCards/Toronto.jpg','/resources/images/cards/Back_infection.jpg',false,'BLUE','Toronto','Infection'),
                                                                                       (24,'/resources/images/cards/infectionCards/Washington DC.jpg','/resources/images/cards/Back_infection.jpg',false,'BLUE','Washington','Infection');

-- Insert city cards
INSERT INTO Card(id,image,back,discarded,type,name,population,city_Colour,card_type) VALUES (25,'/resources/images/cards/cityCards/Atlanta.jpg','/resources/images/cards/Back_player.jpg',false,'PLAYER','Atlanta',486000,'BLUE','City'),
                                                                                            (26,'/resources/images/cards/cityCards/Boston.jpg','/resources/images/cards/Back_player.jpg',false,'PLAYER','Boston',685000,'BLUE','City'),
                                                                                            (27,'/resources/images/cards/cityCards/Calgary.jpg','/resources/images/cards/Back_player.jpg',false,'PLAYER','Calgary',1239000,'RED','City'),
                                                                                            (28,'/resources/images/cards/cityCards/Chicago.jpg','/resources/images/cards/Back_player.jpg',false,'PLAYER','Chicago',2716000,'BLUE','City'),
                                                                                            (29,'/resources/images/cards/cityCards/Dallas.jpg','/resources/images/cards/Back_player.jpg',false,'PLAYER','Dallas',1341000,'RED','City'),
                                                                                            (30,'/resources/images/cards/cityCards/Denver.jpg','/resources/images/cards/Back_player.jpg',false,'PLAYER','Denver',705000,'RED','City'),
                                                                                            (31,'/resources/images/cards/cityCards/Guadalajara.jpg','/resources/images/cards/Back_player.jpg',false,'PLAYER','Guadalajara',1495000,'YELLOW','City'),
                                                                                            (32,'/resources/images/cards/cityCards/Havana.jpg','/resources/images/cards/Back_player.jpg',false,'PLAYER','Havana',2130000,'YELLOW','City'),
                                                                                            (33,'/resources/images/cards/cityCards/Indianapolis.jpg','/resources/images/cards/Back_player.jpg',false,'PLAYER','Indianapolis',872000,'BLUE','City'),
                                                                                            (34,'/resources/images/cards/cityCards/Los Angeles.jpg','/resources/images/cards/Back_player.jpg',false,'PLAYER','Los Angeles',3990000,'RED','City'),
                                                                                            (35,'/resources/images/cards/cityCards/Mexico City.jpg','/resources/images/cards/Back_player.jpg',false,'PLAYER','Mexico City',8851000,'YELLOW','City'),
                                                                                            (36,'/resources/images/cards/cityCards/Miami.jpg','/resources/images/cards/Back_player.jpg',false,'PLAYER','Miami',463000,'YELLOW','City'),
                                                                                            (37,'/resources/images/cards/cityCards/Minneapolis.jpg','/resources/images/cards/Back_player.jpg',false,'PLAYER','Minneapolis',422000,'RED','City'),
                                                                                            (38,'/resources/images/cards/cityCards/Monterrey.jpg','/resources/images/cards/Back_player.jpg',false,'PLAYER','Monterrey',1130000,'YELLOW','City'),
                                                                                            (39,'/resources/images/cards/cityCards/Montreal.jpg','/resources/images/cards/Back_player.jpg',false,'PLAYER','Montreal',1705000,'BLUE','City'),
                                                                                            (40,'/resources/images/cards/cityCards/New Orleans.jpg','/resources/images/cards/Back_player.jpg',false,'PLAYER','New Orleans',393000,'YELLOW','City'),
                                                                                            (41,'/resources/images/cards/cityCards/New York.jpg','/resources/images/cards/Back_player.jpg',false,'PLAYER','New York',8623000,'BLUE','City'),
                                                                                            (42,'/resources/images/cards/cityCards/Phoenix.jpg','/resources/images/cards/Back_player.jpg',false,'PLAYER','Phoenix',1626000,'RED','City'),
                                                                                            (43,'/resources/images/cards/cityCards/San Francisco.jpg','/resources/images/cards/Back_player.jpg',false,'PLAYER','San Francisco',884000,'RED','City'),
                                                                                            (44,'/resources/images/cards/cityCards/Santo Domingo.jpg','/resources/images/cards/Back_player.jpg',false,'PLAYER','Santo Domingo',965000,'YELLOW','City'),
                                                                                            (45,'/resources/images/cards/cityCards/Seattle.jpg','/resources/images/cards/Back_player.jpg',false,'PLAYER','Seattle',724745,'RED','City'),
                                                                                            (46,'/resources/images/cards/cityCards/Tegucigalpa.jpg','/resources/images/cards/Back_player.jpg',false,'PLAYER','Tegucigalpa',1363000,'YELLOW','City'),
                                                                                            (47,'/resources/images/cards/cityCards/Toronto.jpg','/resources/images/cards/Back_player.jpg',false,'PLAYER','Toronto',2732000,'BLUE','City'),
                                                                                            (48,'/resources/images/cards/cityCards/Washington DC.jpg','/resources/images/cards/Back_player.jpg',false,'PLAYER','Washington',694000,'BLUE','City');

-- Insert event cards
INSERT INTO Card(id,image,back,discarded,type,description,name,card_type) VALUES
                                                                              (49,'/resources/images/cards/eventCards/Airlift.jpg','/resources/images/cards/Back_player.jpg',false,'EFFECT','Move 1 pawn to any city.', 'Airlift','Event'),
                                                                              (50,'/resources/images/cards/eventCards/Borrowed Time.jpg','/resources/images/cards/Back_player.jpg',false,'EFFECT','The current player can do 2 additional actions this turn.','Borrowed Time','Event'),
                                                                              (51,'/resources/images/cards/eventCards/One Quiet Night.jpg','/resources/images/cards/Back_player.jpg',false,'EFFECT','Skip the Draw Infection Cards Step this turn.','One Quiet Night','Event'),
                                                                              (52,'/resources/images/cards/eventCards/Remote Treatment.jpg','/resources/images/cards/Back_player.jpg',false,'EFFECT','Return any 2 cubes from the board to the supply.','Remote Treatment','Event');

-- Insert crisis cards
INSERT INTO Card(id,name,image,back,discarded,type,description,active,card_type) VALUES (53,'Contamination','/resources/images/cards/crisisCards/Contamination.jpg','/resources/images/cards/Back_player.jpg',false,'EFFECT','Choose 1 pawn and the colour of its city, then place one cube of that colour in each connected city.','false','Crisis'),
                                                                                        (54,'Hot Spot','/resources/images/cards/crisisCards/Hot Spot.jpg','/resources/images/cards/Back_player.jpg',false,'EFFECT','Draw the bottom card from the infection deck and place 3 matching cubes of that city.','false','Crisis'),
                                                                                        (55,'Limited Options','/resources/images/cards/crisisCards/Limited Options.jpg','/resources/images/cards/Back_player.jpg',false,'EFFECT','Reduce players cards to 5 cards.Discard or play events as needed. When the next crisis card is drawn discard this one.','false','Crisis'),
                                                                                        (56,'Logistics Failure','/resources/images/cards/crisisCards/Logistics Failure.jpg','/resources/images/cards/Back_player.jpg',false,'EFFECT','Resolve the draw infection cards step twice in this turn. If the One Quiet Night event is played, resolve the step once instead. ','false','Crisis'),
                                                                                        (57,'Planes Grounded','/resources/images/cards/crisisCards/Planes Grounded.jpg','/resources/images/cards/Back_player.jpg',false,'EFFECT','Players cannot do the Direct Flight or Charter Flight. One the next crisis card is drawn, discard this one.','false','Crisis'),
                                                                                        (58,'Sanitation Failure','/resources/images/cards/crisisCards/Sanitation Failure.jpg','/resources/images/cards/Back_player.jpg',false,'EFFECT','Advance the infection Rate Marker. Unless it is already in the end of the trac.','false','Crisis');

-- Insert epidemic carts
INSERT INTO Card(id,image,back,discarded,type,description,card_type) VALUES (59,'/resources/images/cards/Epidemic.jpg','/resources/images/cards/Back_player.jpg',false,'EFFECT','1º Increase the infection rate marker by 1. 2ºDraw the bottom of the infection deck and place three cubes on that city and discard that infection card. 3º Shuffle the cards in the infection discard pile and put them on top of the infection deck.','Epidemic'),
                                                                            (60,'/resources/images/cards/Epidemic.jpg','/resources/images/cards/Back_player.jpg',false,'EFFECT','1º Increase the infection rate marker by 1. 2ºDraw the bottom of the infection deck and place three cubes on that city and discard that infection card. 3º Shuffle the cards in the infection discard pile and put them on top of the infection deck.','Epidemic'),
                                                                            (61,'/resources/images/cards/Epidemic.jpg','/resources/images/cards/Back_player.jpg',false,'EFFECT','1º Increase the infection rate marker by 1. 2ºDraw the bottom of the infection deck and place three cubes on that city and discard that infection card. 3º Shuffle the cards in the infection discard pile and put them on top of the infection deck.','Epidemic');

-- Insert viruses
INSERT INTO Virus(id,colour,number,discovered_cure) VALUES (1,'RED',16,false),
                                                          (2,'YELLOW',16,false),
                                                          (3,'BLUE',16,false);
-- Insert a finished game
INSERT INTO Games (id, name, creator_Id, status, is_private, victory, difficulty, start_Time, end_Time)
VALUES (1, 'match1', 2, 'FINISHED', false, true, 'STANDARD', '2023-01-01 10:00:00', '2023-01-01 12:00:00');
INSERT INTO Games (id, name, creator_Id, status, is_private, victory, difficulty, start_Time, end_Time)
VALUES (2, 'match2', 6, 'FINISHED', false, false , 'HEROIC', '2024-10-01 10:00:00', '2024-10-01 10:30:30');

-- Insert a match for the user with id 12
INSERT INTO matches (game_id, user_id)
VALUES (1, 2),
       (1,3),
       (1,4),
       (1,5),
       (2,6),
         (2,7),
         (2,8),
         (2,9);
