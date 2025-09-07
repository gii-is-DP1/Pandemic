package es.us.dp1.l3_04_24_25.pandemic.services.character;

import es.us.dp1.l3_04_24_25.pandemic.model.city.City;
import es.us.dp1.l3_04_24_25.pandemic.model.character.Character;
import es.us.dp1.l3_04_24_25.pandemic.model.character.MoveCityRequest;
import es.us.dp1.l3_04_24_25.pandemic.model.character.MoveCityRequestDTO;
import es.us.dp1.l3_04_24_25.pandemic.repositories.character.MoveCityRequestRepository;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.RequestStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MoveCityRequestService {

    private final MoveCityRequestRepository moveCityRequestRepository;

    private final CharacterService characterService;

    @Autowired
    public MoveCityRequestService(MoveCityRequestRepository moveCityRequestRepository, CharacterService characterService) {
        this.moveCityRequestRepository = moveCityRequestRepository;
        this.characterService = characterService;
    }

    @Transactional(readOnly = true)
    public List<MoveCityRequestDTO> getPendingMoveCityRequests(int receiverId, int gameId) {
        return moveCityRequestRepository.findPendingRequestsByReceiverId(receiverId, gameId).stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
    }

    public MoveCityRequest findById(int id) { return moveCityRequestRepository.findById(id).orElse(null); }

    public void save(MoveCityRequest moveCityRequest) {
        moveCityRequestRepository.save(moveCityRequest);
    }

    @Transactional
    public MoveCityRequestDTO createMoveCityRequest(Character sender, int receiverId, City city, int gameId) {
        Character receiver = characterService.findById(receiverId);
        MoveCityRequest request = new MoveCityRequest();
        request.setSender(sender);
        request.setReceiver(receiver);
        request.setCity(city);
        request.setGameId(gameId); // Asociar al juego
        request.setStatus(RequestStatus.PENDING);
        MoveCityRequest savedRequest = moveCityRequestRepository.save(request);
        return mapToDTO(savedRequest);
    }

    public MoveCityRequestDTO mapToDTO(MoveCityRequest request) {
        MoveCityRequestDTO dto = new MoveCityRequestDTO();
        dto.setId(request.getId());
        dto.setSenderId(request.getSender().getId());
        dto.setReceiverId(request.getReceiver().getId());
        dto.setCityId(request.getCity().getId());
        dto.setGameId(request.getGameId());
        dto.setStatus(request.getStatus());
        return dto;
    }

}
