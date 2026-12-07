package com.virginholidays.backend.test.resource;

import com.virginholidays.backend.test.api.Flight;
import com.virginholidays.backend.test.service.FlightInfoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static java.util.concurrent.CompletableFuture.completedFuture;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * The FlightInfoResource unit tests
 *
 * @author Geoff Perks
 */
@WebMvcTest(FlightInfoResource.class)
class FlightInfoResourceTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FlightInfoService flightInfoService;

    @Test
    void getResultsReturnsFlightsChronologicallyForRequestedDate() throws Exception {
        LocalDate requestedDate = LocalDate.of(2027, 6, 15);
        List<Flight> flights = List.of(
                new Flight(LocalTime.of(9, 0), "Antigua", "ANU", "VS033", List.of(DayOfWeek.TUESDAY)),
                new Flight(LocalTime.of(12, 20), "Cancun", "CUN", "VS093", List.of(DayOfWeek.TUESDAY))
        );

        when(flightInfoService.findFlightByDate(requestedDate))
                .thenReturn(completedFuture(Optional.of(flights)));

        MvcResult mvcResult = mockMvc.perform(get("/2027-06-15/results"))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(mvcResult))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, "no-cache"))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].departureTime", is("09:00")))
                .andExpect(jsonPath("$[0].destination", is("Antigua")))
                .andExpect(jsonPath("$[0].iata", is("ANU")))
                .andExpect(jsonPath("$[0].flightNo", is("VS033")))
                .andExpect(jsonPath("$[1].departureTime", is("12:20")))
                .andExpect(jsonPath("$[1].flightNo", is("VS093")));

        verify(flightInfoService).findFlightByDate(requestedDate);
    }

    @Test
    void getResultsReturnsNoContentWhenNoFlightsFound() throws Exception {
        LocalDate requestedDate = LocalDate.of(2026, 12, 9);

        when(flightInfoService.findFlightByDate(requestedDate))
                .thenReturn(completedFuture(Optional.empty()));

        MvcResult mvcResult = mockMvc.perform(get("/2026-12-09/results"))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(mvcResult))
                .andExpect(status().isNoContent())
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, "no-cache"));

        verify(flightInfoService).findFlightByDate(requestedDate);
    }

    @Test
    void getResultsReturnsBadRequestForInvalidDate() throws Exception {
        MvcResult mvcResult = mockMvc.perform(get("/2026-02-29/results"))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(mvcResult))
                .andExpect(status().isBadRequest())
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, "no-cache"));

        verifyNoInteractions(flightInfoService);
    }

    @Test
    void getResultsReturnsBadRequestForMalformedDateString() throws Exception {
        MvcResult mvcResult = mockMvc.perform(get("/not-a-date/results"))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(mvcResult))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(flightInfoService);
    }
}

