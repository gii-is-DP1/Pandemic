package es.us.dp1.l3_04_24_25.pandemic.repositories.character;

import es.us.dp1.l3_04_24_25.pandemic.model.character.Ability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AbilityRepository extends JpaRepository<Ability, Integer> {

    //Encontrar una habilidad por su id
    Ability findById(int id);

    //Encontrar habilidades por el id de su personaje.
    @Query("SELECT DISTINCT a FROM Ability a WHERE a.character.name = :characterName")
    List<Ability> findAbilitiesByCharacterName(String characterName);
}
