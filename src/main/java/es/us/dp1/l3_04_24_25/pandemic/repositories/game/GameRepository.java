package es.us.dp1.l3_04_24_25.pandemic.repositories.game;

import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.Difficulty;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.StatusGame;
import es.us.dp1.l3_04_24_25.pandemic.model.user.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface GameRepository extends JpaRepository<Game, Integer> {
    // Encontrar juegos según su final (por ejemplo, ganadas o perdidas)
    List<Game> findByVictory(Boolean victory);

    // Buscar juegos que involucran a una cierta dificultad
    List<Game> findByDifficulty(Difficulty difficulty);

    // Encontrar juegos según su estado (por ejemplo, en curso, finalizado)
    List<Game> findByStatus(StatusGame status);

    // Utilizar Optional en lugar de Game directamente
    Optional<Game> findById(Integer id);

    // Contar juegos por estado y dificultad
    Long countByStatus(StatusGame status);
    Long countByDifficulty(Difficulty difficulty);
    // Buscar por dificultad y estado
    List<Game> findByDifficultyAndStatus(Difficulty difficulty, StatusGame status);
    // Encontrar juegos por usuario
    List<Game> findByMatchContains(User user);

    // Encontrar lobbys publicas
    @Query("SELECT g FROM Game g WHERE g.status = 'LOBBY' AND g.isPrivate = false")
    Page<Game> findPublicLobbies(Pageable pageable);
    @Query("SELECT g FROM Game g WHERE LOWER(g.codeLobby) = LOWER(:codeLobby) AND g.status = 'LOBBY' AND g.isPrivate = true")
    Optional<Game> findPrivateLobbyByCodeLobby(@Param("codeLobby") String codeLobby);

    @Query("SELECT g FROM Game g WHERE g.id = :id AND g.status = 'LOBBY' AND g.isPrivate = false")
    Optional<Game> findLobbyByIdAndIsPrivateFalse(@Param("id") Integer id);
    @Query("SELECT g FROM Game g WHERE g.id = :id AND g.status = 'LOBBY' AND g.isPrivate = true")
    Optional<Game> findLobbyByIdAndIsPrivateTrue(@Param("id") Integer id);

    @Query("SELECT g FROM Game g WHERE g.id = :id AND g.status = 'IN_PROGRESS'")
    Optional<Game> findGameByIdAndIsInProgress(@Param("id") Integer id);
    @Modifying
    @Transactional
    @Query("DELETE FROM Game g WHERE g.id = :gameId")
    void deleteMatchByGameId(@Param("gameId") Integer gameId);
    @Query("SELECT g FROM Game g WHERE g.status = 'LOBBY'  AND :user MEMBER OF g.match")
    List<Game> findLobbiesByUser(@Param("user") User user);
    @Query("SELECT g FROM Game g WHERE g.status = 'FINISHED' AND :user MEMBER OF g.match")
    Page<Game> findFinishedGamesByUser(@Param("user") User user, Pageable pageable);
    @Query("SELECT g FROM Game g WHERE g.status='FINISHED'")
    Page<Game> findFinishedGames(Pageable pageable);
    @Query("SELECT g FROM Game g WHERE g.status='IN_PROGRESS'")
    Page<Game> findInProgressGames(Pageable pageable);
    @Query("SELECT g FROM Game g " +
        "JOIN g.match m " +
        "WHERE g.status = 'IN_PROGRESS' " +
        "AND NOT EXISTS (" +
        "  SELECT 1 FROM g.match p " +
        "  WHERE NOT EXISTS (" +
        "    SELECT 1 FROM User u JOIN u.friends f " +
        "    WHERE u.id = p.id AND f.id = :userId" +
        "  )" +
        ")")
    Page<Game> findGamesInProgressWhereUserIsFriend(@Param("userId") Integer  userId, Pageable pageable);

    @Query("SELECT g FROM Game g JOIN g.match u WHERE u = :user AND g.status != 'FINISHED'")
    Optional<Game> findGameByUser(@Param("user") User user);

}
