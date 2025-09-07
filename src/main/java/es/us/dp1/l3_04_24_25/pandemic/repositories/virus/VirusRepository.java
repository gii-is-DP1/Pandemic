package es.us.dp1.l3_04_24_25.pandemic.repositories.virus;

import es.us.dp1.l3_04_24_25.pandemic.model.virus.Virus;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.Colour;
import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VirusRepository extends JpaRepository<Virus, Integer> {

    @Query("SELECT v FROM Virus v WHERE v.game IS NULL")
    List<Virus> findUnassignedViruses();

    // Encontrar virus por su color o tipo (asociado a las enums)
    @Query("SELECT v FROM Virus v WHERE v.colour=:colour AND v.game=:game")
    Virus findByColour(Colour colour, Game game);

    @Query("SELECT v FROM Virus v WHERE v.game=:game")
    List<Virus> findByGame(Game game);

    // Encontrar virus que afectan a una cierta ciudad

    Integer countByColour(Colour colour);

}
