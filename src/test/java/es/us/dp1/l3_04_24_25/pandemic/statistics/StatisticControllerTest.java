package es.us.dp1.l3_04_24_25.pandemic.statistics;

import es.us.dp1.l3_04_24_25.pandemic.controllers.statistic.StatisticsController;
import es.us.dp1.l3_04_24_25.pandemic.exceptions.ResourceNotFoundException;
import es.us.dp1.l3_04_24_25.pandemic.model.statistic.Statistics;
import es.us.dp1.l3_04_24_25.pandemic.services.statistic.StatisticsService;
import es.us.dp1.l3_04_24_25.pandemic.services.user.UserService;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@ExtendWith(MockitoExtension.class)
@Epic("Statistics Management")
@Feature("Statistics Controller")
public class StatisticControllerTest {

    @Mock
    private StatisticsService statisticsService;


    @InjectMocks
    private StatisticsController statisticController;

    private MockMvc mockMvc;

    @Test
    @Story("H24, as a player I want the game to keep track of my statistics so that I can see my progress")
    @Description("Should return the statistics of a user")
    void testGetStatistics() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(statisticController).build();

        Statistics statistics = new Statistics();
        statistics.setTotalMatches(10);
        statistics.setCityCardDrawn(5);

        when(statisticsService.getStatistics(anyInt())).thenReturn(statistics);

        mockMvc.perform(get("/api/v1/statistics/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalMatches").value(10))
            .andExpect(jsonPath("$.cityCardDrawn").value(5));

        verify(statisticsService, times(1)).getStatistics(1);
    }
    @Test
    @Story("H24, as a player I want the game to keep track of my statistics so that I can see my progress")
    @Description("Should return 404 when the user is not found")
    void testGetStatisticsNotFound() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(statisticController)
            .setControllerAdvice(new es.us.dp1.l3_04_24_25.pandemic.exceptions.ExceptionHandlerController())
            .build();

        when(statisticsService.getStatistics(anyInt())).thenThrow(new ResourceNotFoundException("User not found"));

        mockMvc.perform(get("/api/v1/statistics/1"))
            .andExpect(status().isNotFound());

        verify(statisticsService, times(1)).getStatistics(1);
    }
}
