package es.us.dp1.l3_04_24_25.pandemic.controllers.statistic;

import java.util.List;

import es.us.dp1.l3_04_24_25.pandemic.exceptions.BadRequestException;
import es.us.dp1.l3_04_24_25.pandemic.exceptions.ResourceNotFoundException;
import es.us.dp1.l3_04_24_25.pandemic.services.statistic.AchievementService;
import es.us.dp1.l3_04_24_25.pandemic.model.statistic.Achievement;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/achievements")
@Tag(name = "Achievements", description = "The Achievements management API")
@SecurityRequirement(name = "bearerAuth")
public class AchievementRestController {

    private final AchievementService achievementService;

    @Autowired
	public AchievementRestController(AchievementService achievementService) {
		this.achievementService = achievementService;
	}
    @Operation(summary = "Get all achievements", description = "Get all achievements")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "List of achievements retrieved successfully", content = @Content(schema = @Schema(implementation = Achievement.class), mediaType = "application/json")),
        @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content(schema = @Schema()))
    })
    @GetMapping
	public ResponseEntity<List<Achievement>> findAll() {
		return new ResponseEntity<>(achievementService.getAchievements(), HttpStatus.OK);
	}

    @Operation(summary = "Get an achievement by id", description = "Get an achievement by id")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Achievement retrieved successfully", content = @Content(schema = @Schema(implementation = Achievement.class), mediaType = "application/json")),
        @ApiResponse(responseCode = "404", description = "Achievement not found", content = @Content(schema = @Schema())),
        @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content(schema = @Schema()))
    })
	@GetMapping("/{id}")
	public ResponseEntity<Achievement> findAchievement( @Parameter(description = "Id of teh achievement to retrieve") @PathVariable("id") int id){
		Achievement achievementToGet=achievementService.getById(id);
		return new ResponseEntity<>(achievementToGet, HttpStatus.OK);
	}

    @Operation(summary = "Create an achievement", description = "Create an achievement")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Achievement created successfully", content = @Content(schema = @Schema(implementation = Achievement.class), mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema())),
        @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content(schema = @Schema()))
    })
	@PostMapping
	public ResponseEntity<Achievement> createAchievement(@RequestBody @Valid Achievement newAchievement, BindingResult br){
		Achievement result=null;
		if(!br.hasErrors())
			result=achievementService.saveAchievement(newAchievement);
		else
			throw new BadRequestException(br.getAllErrors());
		return new ResponseEntity<>(result,HttpStatus.CREATED);
	}

    @Operation(summary = "Modify an achievement", description = "Modify an achievement")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Achievement modified successfully", content = @Content(schema = @Schema())),
        @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema())),
        @ApiResponse(responseCode = "404", description = "Achievement not found", content = @Content(schema = @Schema())),
        @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content(schema = @Schema()))
    })
	@PutMapping("/{id}")
	public ResponseEntity<Void> modifyAchievement(@RequestBody @Valid Achievement newAchievement, BindingResult br, @Parameter(description = "Id of the achievement to modify")@PathVariable("id") int id) {
		Achievement achievementToUpdate=this.findAchievement(id).getBody();
		if(br.hasErrors())
			throw new BadRequestException(br.getAllErrors());
		else if(newAchievement.getId()==null || !newAchievement.getId().equals(id))
			throw new BadRequestException("Achievement id is not consistent with resource URL:"+id);
		else{
			BeanUtils.copyProperties(newAchievement, achievementToUpdate, "id");
			achievementService.saveAchievement(achievementToUpdate);
		}
		return new ResponseEntity<>(HttpStatus.NO_CONTENT);
	}

    @Operation(summary = "Delete an achievement", description = "Delete an achievement")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Achievement deleted successfully", content = @Content(schema = @Schema())),
        @ApiResponse(responseCode = "404", description = "Achievement not found", content = @Content(schema = @Schema())),
        @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content(schema = @Schema()))
    })
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteAchievement(@Parameter(description = "Id of the achievement to delete")@PathVariable("id") int id){
		findAchievement(id);
		achievementService.deleteAchievementById(id);
		return new ResponseEntity<>(HttpStatus.NO_CONTENT);
	}
}
