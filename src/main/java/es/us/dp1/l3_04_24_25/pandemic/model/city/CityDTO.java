package es.us.dp1.l3_04_24_25.pandemic.model.city;

import es.us.dp1.l3_04_24_25.pandemic.model.character.CharacterDTO;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Getter
@Setter
public class CityDTO {
    private Integer id;
    private String name;
    private Integer xCoordinate;
    private Integer yCoordinate;
    private List<String> connectedCities;
    private Set<CharacterDTO> cityCharacters;
    private Set<CityVirusDTO> cityViruses;
    private Integer gameId;

    public CityDTO(City city) {
        this.id = city.getId();
        this.name = city.getName();
        this.connectedCities = city.getConnectedCities().stream().map(City::getName).toList();
        this.cityCharacters = city.getCharacters().stream().map(CharacterDTO::new).collect(Collectors.toSet());
        this.cityViruses = city.getViruses().stream().map(CityVirusDTO::new).collect(Collectors.toSet());
    }
}
