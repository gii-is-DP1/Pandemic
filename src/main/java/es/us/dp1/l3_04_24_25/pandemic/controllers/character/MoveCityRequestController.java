package es.us.dp1.l3_04_24_25.pandemic.controllers.character;

import es.us.dp1.l3_04_24_25.pandemic.model.character.MoveCityRequestDTO;
import es.us.dp1.l3_04_24_25.pandemic.services.character.ActionService;
import es.us.dp1.l3_04_24_25.pandemic.services.character.MoveCityRequestService;
import es.us.dp1.l3_04_24_25.pandemic.util.ActionResponse;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.RequestStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/v1/movementRequests")
@Tag(name = "Movement Requests", description = "The movement requests management API")
public class MoveCityRequestController {

    private final SimpMessagingTemplate template;
    private final MoveCityRequestService moveCityRequestService;
    private final ActionService actionService;

    public MoveCityRequestController(SimpMessagingTemplate template, MoveCityRequestService moveCityRequestService, ActionService actionService) {
        this.template = template;
        this.moveCityRequestService = moveCityRequestService;
        this.actionService = actionService;
    }

    @Operation(summary = "Retrieve the move requests list", description = "Retrieve the move requests list")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Move requests list retrieved successfully", content = @Content(schema = @Schema(allOf = Boolean.class), mediaType = "application/json")),
        @ApiResponse(responseCode = "404", description = "Move requests not found", content = @Content(schema = @Schema)),
        @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content(schema = @Schema))
    })
    @GetMapping
    public List<MoveCityRequestDTO> getPendingMoveRequests(
        @RequestParam Integer receiverId,
        @RequestParam Integer gameId
    ) {
        List<MoveCityRequestDTO> pendingRequests = moveCityRequestService.getPendingMoveCityRequests(receiverId, gameId);
        // Emitir actualizaciones al WebSocket
        template.convertAndSend("/topic/moveRequest/" + gameId, pendingRequests);
        return pendingRequests;
    }

    // Aceptar una solicitud de intercambio
    @Operation(summary = "Accept a request move", description = "Accept a pending request move")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Character moved successfully", content = @Content(schema = @Schema(allOf = Boolean.class), mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "Character unable to move", content = @Content(schema = @Schema)),
        @ApiResponse(responseCode = "404", description = "RequestID not found", content = @Content(schema = @Schema)),
        @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content(schema = @Schema))
    })
    @PostMapping("/{requestId}/accept")
    public ResponseEntity<ActionResponse> acceptMoveRequest(
        @PathVariable Integer requestId
    ) {
        ActionResponse response = actionService.acceptMoveCityPlayer(requestId, RequestStatus.ACCEPTED);
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    // Rechazar una solicitud de intercambio
    @Operation(summary = "Reject a request move", description = "reject a pending request move")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Move request cancelled successfully", content = @Content(schema = @Schema(allOf = Boolean.class), mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "Player not pending of selection of character", content = @Content(schema = @Schema)),
        @ApiResponse(responseCode = "404", description = "RequestID not found", content = @Content(schema = @Schema)),
        @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content(schema = @Schema))
    })
    @PostMapping("/{requestId}/reject")
    public ResponseEntity<ActionResponse> rejectMoveRequest(
        @PathVariable Integer requestId
    ) {
        ActionResponse response = actionService.cancelMoveCityPlayer(requestId, RequestStatus.REJECTED);
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
}
