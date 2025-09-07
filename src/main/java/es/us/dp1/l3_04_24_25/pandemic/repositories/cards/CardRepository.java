package es.us.dp1.l3_04_24_25.pandemic.repositories.cards;

import es.us.dp1.l3_04_24_25.pandemic.model.cards.Card;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.gameCard.CityCard;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.gameCard.CrisisCard;
import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CardRepository extends JpaRepository<Card, Integer> {

    // Método para buscar cartas que han sido descartadas
    List<Card> findByDiscarded(Boolean discarded);
    @Query("SELECT c FROM Card c WHERE c.game IS NULL")
    List<Card> findUnassignedCards();

    @Query("SELECT c FROM CityCard c WHERE c.name=:name")
    CityCard findCityCardByName(String name);

    @Query("SELECT c FROM CrisisCard c WHERE c.name=:name AND c.game=:game")
    Optional<CrisisCard> findCrisisCardByName(String name, Game game);

    @Query("SELECT c FROM Card c WHERE c.id=:id")
    Optional<Card> findById(Integer id);
}
