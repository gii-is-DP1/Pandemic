package es.us.dp1.l3_04_24_25.pandemic.services.virus;

import es.us.dp1.l3_04_24_25.pandemic.exceptions.ResourceNotFoundException;
import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;
import es.us.dp1.l3_04_24_25.pandemic.model.virus.Virus;
import es.us.dp1.l3_04_24_25.pandemic.model.virus.VirusDTO;
import es.us.dp1.l3_04_24_25.pandemic.repositories.virus.VirusRepository;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.Colour;
import org.jpatterns.gof.BuilderPattern;
import org.jpatterns.gof.PrototypePattern;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
// Se aplica el patrón Builder y prototipe para la creación de objetos de la clase Virus
@BuilderPattern.ConcreteBuilder
@PrototypePattern.ConcretePrototype
public class VirusService {
    private final VirusRepository virusRepository;

    @Autowired
    public VirusService(VirusRepository virusRepository) {
        this.virusRepository = virusRepository;
    }


// REPOSITORY QUERIES

    public List<Virus> findByGame(Game game) { return virusRepository.findByGame(game); }

    public Virus findByColour(Colour colour , Game game) {
        return virusRepository.findByColour(colour, game);
    }

    public Virus findById(Integer id) {
        return virusRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Virus", "id", id));
    }

    public void save(Virus virus) { virusRepository.save(virus); }


// INITIALIZING
    public void initializeViruses(Game game) {
        List<Virus> viruses = virusRepository.findUnassignedViruses();
        Set<Virus> gameViruses = new HashSet<>();

        for (Virus virus : viruses) {
            // create new virus entry
            Virus newVirus = new Virus();
            BeanUtils.copyProperties(virus, newVirus,"id","game");
            newVirus.setGame(game);

            // Save viruses to repository
            gameViruses.add(newVirus);
            virusRepository.save(newVirus);
            System.out.println(newVirus.getId().toString() + newVirus.getNumber() + newVirus.getGame() + newVirus.getDiscoveredCure() + newVirus.getColour());
        }
    }

// DTOs
    public VirusDTO mapCityToDTO(Virus virus) {
        VirusDTO dto = new VirusDTO();
        dto.setId(virus.getId());
        dto.setColour(virus.getColour());
        dto.setNumber(virus.getNumber());
        dto.setDiscoveredCure(virus.getDiscoveredCure());
        dto.setGameId(virus.getGame().getId());
        return dto;
    }
}
