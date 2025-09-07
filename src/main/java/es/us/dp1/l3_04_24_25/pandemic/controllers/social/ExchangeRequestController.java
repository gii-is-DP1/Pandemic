package es.us.dp1.l3_04_24_25.pandemic.controllers.social;


import es.us.dp1.l3_04_24_25.pandemic.model.social.ExchangeRequestDTO;
import es.us.dp1.l3_04_24_25.pandemic.services.social.ExchangeRequestService;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.RequestStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/v1/exchange-requests")
@Tag(name = "Exchange Requests", description = "The exchange requests management API")
public class ExchangeRequestController {

    private final SimpMessagingTemplate template;
    private final ExchangeRequestService exchangeRequestService;

    @Autowired
    public ExchangeRequestController(ExchangeRequestService exchangeRequestService, SimpMessagingTemplate template) {
        this.exchangeRequestService = exchangeRequestService;
        this.template = template;
    }

    @Operation(summary = "Request an exchange", description = "Request an exchange with another player.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Exchange requested successfully", content = @Content(schema = @Schema(allOf = Boolean.class), mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema)),
        @ApiResponse(responseCode = "404", description = "Character not found", content = @Content(schema = @Schema)),
        @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content(schema = @Schema))
    })
    @PostMapping
    public ResponseEntity<ExchangeRequestDTO> createExchangeRequest(@RequestParam Integer senderId,
                                                                    @RequestParam Integer receiverId,
                                                                    @RequestParam Integer cardId,
                                                                    @RequestParam Integer gameId) {

        ExchangeRequestDTO createdRequest = exchangeRequestService.createExchangeRequest(senderId, receiverId, cardId, gameId);
        // Notificar al receptor
        template.convertAndSend(
            "/topic/exchange/" + gameId,
            createdRequest
        );

        return ResponseEntity.ok(createdRequest);
    }

    @GetMapping
    public List<ExchangeRequestDTO> getPendingRequests(
        @RequestParam Integer receiverId,
        @RequestParam Integer gameId
    ) {
        List<ExchangeRequestDTO> pendingRequests = exchangeRequestService.getPendingRequests(receiverId, gameId);

        // Emitir actualizaciones al WebSocket
        template.convertAndSend("/topic/exchange/" + gameId, pendingRequests);

        return pendingRequests;
    }

    @Operation(summary = "Exchange cards between players", description = "Allows a player to exchange cards with another player.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Cards exchanged successfully", content = @Content(schema = @Schema(allOf = Boolean.class), mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema)),
        @ApiResponse(responseCode = "404", description = "Game, character, or card not found", content = @Content(schema = @Schema)),
        @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content(schema = @Schema))
    })
    // Aceptar una solicitud de intercambio
    @PostMapping("/{requestId}/accept")
    public ResponseEntity<String> acceptExchangeRequest(
        @PathVariable Integer requestId
    ) {
        exchangeRequestService.respondToExchangeRequest(requestId, RequestStatus.ACCEPTED);
        return ResponseEntity.ok("Exchange request accepted.");
    }

    @Operation(summary = "Cancel exchange", description = "Cancel an exchange request.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Exchange cancelled successfully", content = @Content(schema = @Schema(allOf = Boolean.class), mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema)),
        @ApiResponse(responseCode = "404", description = "Character not found", content = @Content(schema = @Schema)),
        @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content(schema = @Schema))
    })
    @PostMapping("/{requestId}/reject")
    public ResponseEntity<String> rejectExchangeRequest(
        @PathVariable Integer requestId
    ) {
        exchangeRequestService.respondToExchangeRequest(requestId, RequestStatus.REJECTED);
        return ResponseEntity.ok("Exchange request rejected.");
    }
}
