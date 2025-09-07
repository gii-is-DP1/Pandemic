package es.us.dp1.l3_04_24_25.pandemic.services.city;

import es.us.dp1.l3_04_24_25.pandemic.model.city.BoardGraph;
import es.us.dp1.l3_04_24_25.pandemic.model.city.City;
import es.us.dp1.l3_04_24_25.pandemic.model.city.CityDTO;
import es.us.dp1.l3_04_24_25.pandemic.repositories.city.CityRepository;
import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;
import es.us.dp1.l3_04_24_25.pandemic.repositories.game.GameRepository;
import org.jpatterns.gof.BuilderPattern;
import org.jpatterns.gof.PrototypePattern;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
// Se aplica el patrón Builder y prototipe para la creación de objetos de la clase City
@BuilderPattern.ConcreteBuilder
@PrototypePattern.ConcretePrototype
public class CityService {

    private final CityRepository cityRepository;
    private BoardGraph masterGraph;
    private final GameRepository gameRepository;

    @Autowired
    public CityService( GameRepository gameRepository,CityRepository cityRepository) {
        this.gameRepository = gameRepository;
        this.cityRepository = cityRepository;
    }


// REPOSITORY QUERIES

    public City findCityByNameAndGame(String name, Game game) {return cityRepository.findCityByNameAndGame(name, game);}

    public void save(City city) { cityRepository.save(city); }

    public City findById(int id) { return cityRepository.findById(id).orElse(null); }

// INITIALIZING

    private void initializeMasterGraph(Game game) {
        List<City> cities = cityRepository.findCitiesByGame(game);
        List<List<City>> cityConnections = cityRepository.findConnectionsByGame(game);
        this.masterGraph = new BoardGraph(cities, cityConnections);
    }

    public void initializeGameCitiesGraph(Game game) {

        initializeMasterGraph(game);
        BoardGraph graph= new BoardGraph(masterGraph.getBoard(), cityRepository);
        game.setBoardGraph(graph);
        gameRepository.save(game);
    }

    public void initializeGameCities(Game game) {
        List<City> cities = cityRepository.findUnassignedCities();
        Map<String, City> newCitiesMap = new HashMap<>();

        // Crear nuevas instancias de City y guardarlas en el mapa
        for (City originalCity : cities) {
            City city = new City();
            BeanUtils.copyProperties(originalCity, city, "id", "characters", "viruses", "connectedCities"); // Excluir colecciones
            city.setId(null); // Asegurar que la nueva ciudad tenga un ID único
            city.setGame(game);
            city.setCharacters(new HashSet<>()); // Inicializar como vacío
            city.setViruses(new HashSet<>()); // Inicializar como vacío
            cityRepository.save(city);
            game.addCity(city);
            newCitiesMap.put(originalCity.getName(), city); // Usar el nombre como identificador único
        }

        // Reasignar las conexiones de connectedCities
        for (City originalCity : cities) {
            City newCity = newCitiesMap.get(originalCity.getName());
            reassignConnectedCities(originalCity, newCity, newCitiesMap);
            cityRepository.save(newCity);
        }

        gameRepository.save(game);
    }

    private void reassignConnectedCities(City originalCity, City newCity, Map<String, City> newCitiesMap) {
        List<City> newConnectedCities = new ArrayList<>();
        for (City connectedCity : originalCity.getConnectedCities()) {
            newConnectedCities.add(newCitiesMap.get(connectedCity.getName()));
        }
        newCity.setConnectedCities(newConnectedCities);
    }


// DTOs

    public CityDTO mapCityToDTO(City city){
        return new CityDTO(city);
    }

}
