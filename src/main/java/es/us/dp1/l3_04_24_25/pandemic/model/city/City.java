package es.us.dp1.l3_04_24_25.pandemic.model.city;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import es.us.dp1.l3_04_24_25.pandemic.model.NamedEntity;
import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;
import es.us.dp1.l3_04_24_25.pandemic.model.character.Character;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Objects;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "Cities")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")
public class City extends NamedEntity {

    @ManyToMany
    @JoinTable(
        name = "city_connections",
        joinColumns = @JoinColumn(name = "city_id"),
        inverseJoinColumns = @JoinColumn(name = "connected_city_id")
    )
    private List<City> connectedCities;

    @ManyToOne
    @JoinColumn(name = "gameId")
    @JsonBackReference("game-cities")
    private Game game;

    @OneToMany(mappedBy = "actualCity", fetch = FetchType.EAGER)
    private Set<Character> characters;

    @OneToMany(mappedBy = "city")
    private Set<CityVirus> viruses;


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        City city = (City) o;
        return Objects.equals(id, city.id) && Objects.equals(this.getName(), city.getName());
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, this.getName()); // Usar solo los campos no coleccionables
    }

    public void addCityVirus(CityVirus cityVirus) {
        this.getViruses().add(cityVirus);
    }

    public void addCharacter(Character character) {
        characters.add(character);
    }

    public void deleteCharacter(Character character) {
        characters.remove(character);
    }
}
