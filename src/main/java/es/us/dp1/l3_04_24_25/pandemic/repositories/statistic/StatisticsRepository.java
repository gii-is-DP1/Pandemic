package es.us.dp1.l3_04_24_25.pandemic.repositories.statistic;

import es.us.dp1.l3_04_24_25.pandemic.model.statistic.Statistics;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.Difficulty;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;


@Repository
public interface StatisticsRepository extends JpaRepository<Statistics, Integer> {
    @Query("SELECT AVG(CASE WHEN c.name = 'Generalist' THEN 1 ELSE 0 END) FROM User u JOIN u.characters c WHERE u.id = :userId")
    Double findAverageTimesGeneralistByUser(@Param("userId") Integer userId);
    @Query("SELECT AVG(CASE WHEN c.name = 'Medic' THEN 1 ELSE 0 END) FROM User u JOIN u.characters c WHERE u.id = :userId")
    Double findAverageTimesMedicByUser(@Param("userId") Integer userId);
    @Query("SELECT AVG(CASE WHEN c.name = 'Researcher' THEN 1 ELSE 0 END) FROM User u JOIN u.characters c WHERE u.id = :userId")
    Double findAverageTimesResearcherByUser(@Param("userId") Integer userId);
    @Query("SELECT AVG(CASE WHEN c.name = 'Dispatcher' THEN 1 ELSE 0 END) FROM User u JOIN u.characters c WHERE u.id = :userId")
    Double findAverageTimesDispatcherByUser(@Param("userId") Integer userId);
    @Query("SELECT g.difficulty FROM Game g JOIN g.match m WHERE m.id = :userId AND g.status <>  es.us.dp1.l3_04_24_25.pandemic.util.enums.StatusGame.LOBBY GROUP BY g.difficulty ORDER BY COUNT(g) DESC")
    List<Difficulty> findMostPlayedDifficultyByUser(@Param("userId") Integer userId);
    @Query("SELECT AVG(CASE WHEN g.victory = true THEN 1 ELSE 0 END) FROM Game g JOIN g.match m WHERE m.id = :userId")
    Double findAverageWinRateByUser(@Param("userId") Integer userId);
}
