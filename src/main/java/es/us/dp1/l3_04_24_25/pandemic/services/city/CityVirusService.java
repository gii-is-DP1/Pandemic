package es.us.dp1.l3_04_24_25.pandemic.services.city;

import es.us.dp1.l3_04_24_25.pandemic.exceptions.BadRequestException;
import es.us.dp1.l3_04_24_25.pandemic.exceptions.ResourceNotFoundException;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.Card;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.infectionCard.InfectionCard;
import es.us.dp1.l3_04_24_25.pandemic.model.city.City;
import es.us.dp1.l3_04_24_25.pandemic.model.city.CityVirus;
import es.us.dp1.l3_04_24_25.pandemic.model.city.CityVirusDTO;
import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;
import es.us.dp1.l3_04_24_25.pandemic.repositories.game.GameRepository;
import es.us.dp1.l3_04_24_25.pandemic.model.virus.Virus;
import es.us.dp1.l3_04_24_25.pandemic.repositories.city.CityVirusRepository;
import es.us.dp1.l3_04_24_25.pandemic.services.statistic.StatisticsService;
import es.us.dp1.l3_04_24_25.pandemic.services.virus.VirusService;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.StatusGame;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.Colour;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
public class CityVirusService {

    private final GameRepository gameRepository;
    private final CityVirusRepository cityVirusRepository;
    private final CityService cityService;
    private final VirusService virusService;
    private final StatisticsService statisticsService;

    @Autowired
    public CityVirusService(CityService cityService, GameRepository gameRepository, CityVirusRepository cityVirusRepository, VirusService virusService, StatisticsService statisticsService) {
        this.gameRepository = gameRepository;
        this.cityVirusRepository = cityVirusRepository;
        this.cityService = cityService;
        this.virusService = virusService;
        this.statisticsService = statisticsService;
    }

// REPOSITORY QUERIES

    public Virus getVirusByColour(Colour colour, Game game) {
        return virusService.findByColour(colour, game);
    }

    public CityVirus getCityVirusByCityAndVirus(Integer cityId, Integer virusId) {
        return cityVirusRepository.findByCity_IdAndVirus_Id(cityId, virusId);
    }

    public void save(CityVirus cityVirus) { cityVirusRepository.save(cityVirus); }


// INITIALIZING

    public void initializeCityViruses(Game game) {
        List<Card> deck = game.getCards();
        Set<City> cities = game.getCities();

        int cont = 3;
        for (int i = 0; i < 6; i++) {
            InfectionCard card = deck.stream()
                .filter(c -> c instanceof InfectionCard && c.getDiscarded().equals(false))
                .map(InfectionCard.class::cast)
                .findFirst()
                .get();
            card.setDiscarded(true);

            // find city
            City city = cities.stream()
                .filter(c -> c.getName().equals(card.getNameCity()))
                .findFirst().get();

            // find and update virus
            Virus virus = virusService.findByColour(card.getColour(),game);
            virus.setNumber(virus.getNumber()-cont);
            virusService.save(virus);

            // creation of entity cityVirus
            CityVirus cityVirus = new CityVirus();
            cityVirus.setCity(city);
            cityVirus.setVirus(virus);
            cityVirus.setQuantity(cont);
            cityVirus.setGame(game);
            cityVirusRepository.save(cityVirus);

            // add cityVirus to city
            city.addCityVirus(cityVirus);

            if (i%2==1) cont--; // every 2 cities, the number of viruses added to the cities is reduced
        }

        game.setCards(deck);
        game.setCities(cities);
        gameRepository.save(game);
    }


// DTOs

    public CityVirusDTO mapCityVirusToDTO(CityVirus cityVirus){
        return new CityVirusDTO(cityVirus);
    }


// INFECTION

    public void addVirusesToCity(City city, Virus virus, Integer quantity, Game game, City originCity) {
        Boolean enoughViruses = checkIfEnoughViruses(virus, quantity, game);
        int currentQuantity = city.getViruses().stream()
            .mapToInt(CityVirus::getQuantity)
            .sum();
        if (enoughViruses) {
            if (currentQuantity == 3) {
                overflow(city, virus, game, originCity);
            } else if (currentQuantity < 3 && currentQuantity + quantity > 3) {
                // Añadir lo justo de ese virus hasta cantidad 3
                int quantityToAdd = 3 - currentQuantity;
                addVirus(city, virus, quantityToAdd);
                overflow(city, virus, game, originCity);
            } else {
                // Añadir el numero virus a la ciudad
                addVirus(city, virus, quantity);
            }
        }
    }

    public void addVirus(City city, Virus virus, Integer quantity) {
        CityVirus cityVirus = findOrCreateCityVirus(city, virus);

        updateCityVirusQuantity(cityVirus, quantity);
        updateVirusCount(virus, quantity);

        saveEntities(city, cityVirus, virus);
    }

    public void removeVirusesFromCity(City city, Integer quantity, Virus virus) {
        int currentQuantity = city.getViruses().stream()
            .filter(cv -> cv.getVirus().equals(virus))
            .mapToInt(CityVirus::getQuantity)
            .sum();

        // Si no hay virus de este tipo, no hacemos nada
        if (currentQuantity == 0) {
            return;
        }

        // Ajustar la cantidad a eliminar si supera el actual
        int quantityToRemove = Math.min(currentQuantity, quantity);

        // Remover virus de la ciudad
        removeVirus(city, virus, quantityToRemove);
    }

    private void removeVirus(City city, Virus virus, Integer quantity) {
        // Buscar o crear la relación CityVirus
        CityVirus cityVirus = findOrCreateCityVirus(city, virus);

        // Actualizar la cantidad de virus en la ciudad
        updateCityVirusQuantity(cityVirus, -quantity);

        // Actualizar la cantidad global del virus
        updateVirusCount(virus, -quantity);

        // Guardar los cambios
        saveEntities(city, cityVirus, virus);
    }


    private CityVirus findOrCreateCityVirus(City city, Virus virus) {
        return city.getViruses().stream()
            .filter(cv -> cv.getVirus().equals(virus))
            .findFirst()
            .orElseGet(() -> createAndAddCityVirus(city, virus));
    }

    public CityVirus createAndAddCityVirus(City city, Virus virus) {
        CityVirus cityVirus = new CityVirus();
        cityVirus.setCity(city);
        cityVirus.setVirus(virus);
        cityVirus.setGame(city.getGame());
        cityVirus.setQuantity(0);

        cityVirusRepository.save(cityVirus);
        city.getViruses().add(cityVirus);

        return cityVirus;
    }

    private void updateCityVirusQuantity(CityVirus cityVirus, Integer quantity) {
        cityVirus.setQuantity(cityVirus.getQuantity() + quantity);
        cityVirusRepository.save(cityVirus);
    }

    private void updateVirusCount(Virus virus, Integer quantity) {
        virus.setNumber(virus.getNumber() - quantity);
        virusService.save(virus);
    }

    private void saveEntities(City city, CityVirus cityVirus, Virus virus) {
        cityService.save(city);
        cityVirusRepository.save(cityVirus);
        virusService.save(virus);
    }

    private void overflow(City city, Virus virus, Game game, City originCity) {
        // 1º Se aumenta el nivel de out break en 1, si se llega a 4 se pierde la partida
        int outbreakLevel = game.getOutbreakLevel() + 1;
        game.setOutbreakLevel(outbreakLevel);
        if (outbreakLevel == 4) {
            loseMatch(game);
        } else {
            // 2º Se infectan las ciudades adyacentes con un cubo del mismo color, pudiendose producir mas out breaks
            gameRepository.save(game);
            // Creamos una copia de la lista de ciudades adyacentes para evitar ConcurrentModificationException con el overflow del overflow si lo hubiera
            List<City> connectedCities = new ArrayList<>(city.getConnectedCities());
            for (City connectedCity : connectedCities) {
                if (!connectedCity.getName().equals(originCity.getName())) {
                    addVirusesToCity(connectedCity, virus, 1, game, originCity);
                }
            }
        }
    }

    private Boolean checkIfEnoughViruses(Virus virus, Integer quantity, Game game){
        if (virus.getNumber()<quantity){
            // Se perdio si nos quedamos sin cubos de un tipo de virus
            loseMatch(game);
            return false;
        }
        return true;
    }
    // Metodo que permite a un jugador quitar viruses de una ciudad
    // Un jugador podra elegir que virus quitar de una ciudad
    public CityVirus findCityVirus(City city, Virus virus) {
        return city.getViruses().stream()
            .filter(cv -> cv.getVirus().equals(virus))
            .findFirst()
            .orElseThrow(() -> new ResourceNotFoundException("City does not have this virus"));
    }



    public void loseMatch(Game game) {
        game.setStatus(StatusGame.FINISHED);
        game.setVictory(false);
        game.setEndTime(LocalDateTime.now());
        statisticsService.setTimePlayed(game);
        statisticsService.setWinMatches(game);
        gameRepository.save(game);
    }

    public void validateVirusNotCured(Virus virus) {
        if (virus.getDiscoveredCure()) {
            throw new BadRequestException("The vaccine for this virus has already been discovered");
        }
    }
}
