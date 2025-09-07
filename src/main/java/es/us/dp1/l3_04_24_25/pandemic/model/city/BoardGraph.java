package es.us.dp1.l3_04_24_25.pandemic.model.city;

import es.us.dp1.l3_04_24_25.pandemic.model.cards.gameCard.CityCard;
import es.us.dp1.l3_04_24_25.pandemic.repositories.city.CityRepository;
import lombok.Getter;
import lombok.Setter;
import org.jgrapht.graph.DefaultEdge;
import org.jgrapht.graph.SimpleGraph;
import org.jgrapht.Graph;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import es.us.dp1.l3_04_24_25.pandemic.model.character.Character;

@Getter
@Setter
public class BoardGraph {
    private Graph<City, DefaultEdge> board;
    private CityRepository cityRepository;


    // Constructor original
    public BoardGraph( List<City> cities, List<List<City>> cityConnections) {
        this.board = new SimpleGraph<>(DefaultEdge.class);
        for (City city : cities) {
            board.addVertex(city);
        }
        for (List<City> cityConnection : cityConnections) {
            City city1 = cityConnection.get(0);
            City city2 = cityConnection.get(1);
            board.addEdge(city1, city2);
        }
    }

    // Constructor para clonar el grafo
    public BoardGraph(Graph<City, DefaultEdge> board, CityRepository cityRepository) {
        this.cityRepository = cityRepository;
        this.board = new SimpleGraph<>(DefaultEdge.class);
        for (City city : board.vertexSet()) {
            this.board.addVertex(city);
        }
        for (DefaultEdge edge : board.edgeSet()) {
            City source = board.getEdgeSource(edge);
            City target = board.getEdgeTarget(edge);
            this.board.addEdge(source, target);
        }
    }

    public Set<City> getAllCities() {
        return board.vertexSet();
    }

    public Set<City> getConnectedCities(City city) {
        return board.edgesOf(city).stream()
            .map(edge -> board.getEdgeSource(edge).equals(city) ? board.getEdgeTarget(edge) : board.getEdgeSource(edge))
            .collect(Collectors.toSet());
    }
    // En este metodo se calculan solo los posibles movimientos de un jugador, no se maneja el servicio de cartas players ni city, eso se hace en otro metodo, que sea el que llame a este metodo
    public Set<City> possibleMovements(City currentCity, Character player) {
        Set<City> possibleCities = board.edgesOf(currentCity).stream()
            .map(edge -> board.getEdgeSource(edge).equals(currentCity) ? board.getEdgeTarget(edge) : board.getEdgeSource(edge))
            .collect(Collectors.toSet());

        List<CityCard> cityCards = player.getCards().stream()
            .filter(card -> card instanceof CityCard)
            .map(card -> (CityCard) card)
            .toList();

        for (CityCard card : cityCards) {
            City cardCity = cityRepository.findCityByNameAndGame(card.getName(), player.getGame());
            if (!cardCity.equals(currentCity)) {
                possibleCities.add(cardCity);
            } else {
                possibleCities.addAll(board.vertexSet().stream()
                    .filter(city -> !city.equals(currentCity))
                    .collect(Collectors.toSet()));
            }
        }

        return possibleCities;
    }
}
