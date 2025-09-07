package es.us.dp1.l3_04_24_25.pandemic.controllers.statistic;

import es.us.dp1.l3_04_24_25.pandemic.model.statistic.Statistics;
import es.us.dp1.l3_04_24_25.pandemic.services.statistic.StatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/statistics")
@Tag(name = "Statistics", description = "Statistics API")
public class StatisticsController {
    private final StatisticsService statisticsService;
    @Autowired
    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }
    @Operation(summary = "Get statistics", description = "Get the statistics of a user")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Statistics retrieved successfully",content = @Content(schema = @Schema(implementation = StatisticsService.class), mediaType = "application/json")),
        @ApiResponse(responseCode = "404", description = "User not found",content = @Content(schema = @Schema())),
        @ApiResponse(responseCode = "500", description = "Internal server error",content = @Content(schema = @Schema()))
    })
    @GetMapping("/{userId}")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<Statistics> getStatistics(@Parameter(description = "Id of the user to get the statistics of") @PathVariable Integer userId) {
        return ResponseEntity.ok(statisticsService.getStatistics(userId));
    }
}
