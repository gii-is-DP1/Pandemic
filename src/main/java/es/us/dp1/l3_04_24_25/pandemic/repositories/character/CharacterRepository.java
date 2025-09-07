package es.us.dp1.l3_04_24_25.pandemic.repositories.character;

import es.us.dp1.l3_04_24_25.pandemic.model.character.Character;
import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CharacterRepository extends JpaRepository<Character, Integer> {

    //Encontrar un personaje por su id
    @Query("SELECT c FROM Character c WHERE c.id=:id")
    Optional<Character> findById(Integer id);

    @Query("SELECT c FROM Character c WHERE c.game=:game")
    List<Character> findByGame(Game game);

    @Query("SELECT c FROM Character c WHERE c.user IS NULL")
    List<Character> findUnassignedCharacters();

    @Query("SELECT c FROM Character c WHERE c.name=:name AND c.game.id=:gameId")
    Optional<Character> findByUserAndGame(String name, Integer gameId);
}
