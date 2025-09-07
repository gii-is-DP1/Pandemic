package es.us.dp1.l3_04_24_25.pandemic.repositories.city;

import es.us.dp1.l3_04_24_25.pandemic.model.city.City;
import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

@Repository
public interface CityRepository extends JpaRepository<City, Integer> {
    List<City> findCitiesByGame(Game game);
    // Buscar todas las conexiones entre ciudades
    @Query("SELECT c1, c2 FROM City c1 JOIN c1.connectedCities c2 WHERE c1.game = :game AND c2.game = :game")
    List<List<City>> findConnectionsByGame(Game game);
    // Buscar todas las conexiones entre ciudades
    @Query("SELECT c FROM City c WHERE c.game IS NULL")
    List<City> findUnassignedCities();
    // Busar ciudad en base a su nombre y juego
    @Query("SELECT c FROM City c WHERE c.name = :name AND c.game = :game")
    City findCityByNameAndGame(@Param("name") String name, @Param("game") Game game);

}
