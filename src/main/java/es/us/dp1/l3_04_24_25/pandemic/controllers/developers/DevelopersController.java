package es.us.dp1.l3_04_24_25.pandemic.controllers.developers;

import java.io.FileReader;
import java.io.IOException;
import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.maven.model.Developer;
import org.apache.maven.model.Model;
import org.apache.maven.model.io.xpp3.MavenXpp3Reader;
import org.codehaus.plexus.util.xml.pull.XmlPullParserException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/developers")
@Tag(name = "Developers", description = " The Developers Management  API")
public class DevelopersController {
    List<Developer> developers;
    @Operation(summary = "Get all developers",description = "Get all developers")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "List of developers", content=@Content(schema = @Schema(implementation = Developer.class), mediaType = "application/json")),
        @ApiResponse(responseCode = "500", description = "Internal Server Error", content=@Content(schema = @Schema()))
    })
    @GetMapping
    public List<Developer> getDevelopers(){
        if(developers==null)
            loadDevelopers();
        return developers;
    }

    private void loadDevelopers(){
        MavenXpp3Reader reader = new MavenXpp3Reader();
        try {
            Model model = reader.read(new FileReader("pom.xml"));
            developers=model.getDevelopers();
        } catch (IOException | XmlPullParserException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

    }


}
