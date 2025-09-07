package es.us.dp1.l3_04_24_25.pandemic.services.social;

import es.us.dp1.l3_04_24_25.pandemic.exceptions.*;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.Card;
import es.us.dp1.l3_04_24_25.pandemic.model.social.ExchangeRequest;
import es.us.dp1.l3_04_24_25.pandemic.model.character.Character;
import es.us.dp1.l3_04_24_25.pandemic.model.social.ExchangeRequestDTO;
import es.us.dp1.l3_04_24_25.pandemic.repositories.social.ExchangeRequestRepository;
import es.us.dp1.l3_04_24_25.pandemic.services.cards.CardService;
import es.us.dp1.l3_04_24_25.pandemic.services.character.ActionService;
import es.us.dp1.l3_04_24_25.pandemic.services.character.CharacterService;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.RequestStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ExchangeRequestService {

    private final Logger logger = LoggerFactory.getLogger(ExchangeRequestService.class);

    private final ExchangeRequestRepository exchangeRequestRepository;

    private final CharacterService characterService;

    private final CardService cardService;

    private final ActionService actionService;

    @Autowired
    public ExchangeRequestService(ExchangeRequestRepository exchangeRequestRepository, CharacterService characterService, CardService cardService, ActionService actionService) {
        this.exchangeRequestRepository = exchangeRequestRepository;
        this.characterService = characterService;
        this.cardService = cardService;
        this.actionService = actionService;

    }

    @Transactional(readOnly = true)
    public List<ExchangeRequestDTO> getPendingRequests(int receiverId, int gameId) {
        return exchangeRequestRepository.findPendingRequestsByReceiverId(receiverId, gameId).stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
    }

    @Transactional
    public ExchangeRequestDTO createExchangeRequest(int senderId, int receiverId, int cardId, int gameId) {
        Character sender = characterService.findById(senderId);
        Character receiver = characterService.findById(receiverId);
        Card card = cardService.findById(cardId);

        actionService.validateExchange(sender, receiver, card);

        ExchangeRequest request = new ExchangeRequest();
        request.setSender(sender);
        request.setReceiver(receiver);
        request.setCard(card);
        request.setGameId(gameId); // Asociar al juego
        request.setStatus(RequestStatus.PENDING);

        ExchangeRequest savedRequest = exchangeRequestRepository.save(request);
        return mapToDTO(savedRequest);
    }

    @Transactional
    public void respondToExchangeRequest(int requestId, RequestStatus status) {
        ExchangeRequest request = exchangeRequestRepository.findById(requestId)
            .orElseThrow(() -> new ResourceNotFoundException("Exchange request not found"));

        if (status == RequestStatus.ACCEPTED) {
            Card card = request.getCard();
            Character sender = request.getSender();
            Character receiver = request.getReceiver();


            actionService.exchangeCard(sender, receiver, card);
        } else {
            actionService.cancelExchange(request.getSender());
        }

        request.setStatus(status);
        exchangeRequestRepository.save(request);
    }

    public ExchangeRequestDTO mapToDTO(ExchangeRequest request) {
        ExchangeRequestDTO dto = new ExchangeRequestDTO();
        dto.setId(request.getId());
        dto.setSenderId(request.getSender().getId());
        dto.setReceiverId(request.getReceiver().getId());
        dto.setCardId(request.getCard().getId());
        dto.setGameId(request.getGameId());
        dto.setStatus(request.getStatus());
        return dto;
    }
}



