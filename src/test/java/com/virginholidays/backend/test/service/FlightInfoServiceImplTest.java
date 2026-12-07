package com.virginholidays.backend.test.service;

import com.virginholidays.backend.test.api.Flight;
import com.virginholidays.backend.test.repository.FlightInfoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

import static java.util.concurrent.CompletableFuture.completedFuture;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

/**
 * The FlightInfoServiceImpl unit tests
 *
 * @author Geoff Perks
 */
@ExtendWith(MockitoExtension.class)
class FlightInfoServiceImplTest {

    @Mock
    private FlightInfoRepository flightInfoRepository;

    @InjectMocks
    private FlightInfoServiceImpl service;

    @Test
    void findFlightByDateFiltersByDayOfWeekAndSortsChronologically() throws ExecutionException, InterruptedException {
        Flight lateMonday = new Flight(LocalTime.of(15, 35), "Las Vegas", "LAS", "VS044", List.of(DayOfWeek.MONDAY));

        Flight earlyMondayB = new Flight(LocalTime.of(9, 0), "St Lucia", "UVF", "VS089", List.of(DayOfWeek.MONDAY));
        Flight earlyMondayA = new Flight(LocalTime.of(9, 0), "Grenada", "GND", "VS089", List.of(DayOfWeek.MONDAY));
        Flight midMonday = new Flight(LocalTime.of(11, 5), "Barbados", "BGI", "VS029", List.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY));
        Flight tuesdayOnly = new Flight(LocalTime.of(9, 0), "Antigua", "ANU", "VS033", List.of(DayOfWeek.TUESDAY));

        when(flightInfoRepository.findAll())
                .thenReturn(completedFuture(Optional.of(List.of(lateMonday, earlyMondayB, earlyMondayA, midMonday, tuesdayOnly))));

        // 2026-12-07 is a Monday
        Optional<List<Flight>> result = service.findFlightByDate(LocalDate.of(2026, 12, 7))
                .toCompletableFuture()
                .get();

        assertThat(result.isPresent(), equalTo(true));
        assertThat(result.get(), contains(earlyMondayA, earlyMondayB, midMonday, lateMonday));
    }

    @Test
    void findFlightByDateSupportsLeapDayInLeapYear() throws ExecutionException, InterruptedException {
        Flight thursdayFlight = new Flight(LocalTime.of(10, 0), "Antigua", "ANU", "VS033", List.of(DayOfWeek.THURSDAY));
        Flight sundayFlight = new Flight(LocalTime.of(9, 0), "Tobago", "TAB", "VS097", List.of(DayOfWeek.SUNDAY));

        when(flightInfoRepository.findAll())
                .thenReturn(completedFuture(Optional.of(List.of(thursdayFlight, sundayFlight))));

        // 2024-02-29 is a Thursday
        Optional<List<Flight>> result = service.findFlightByDate(LocalDate.of(2024, 2, 29))
                .toCompletableFuture()
                .get();

        assertThat(result.isPresent(), equalTo(true));
        assertThat(result.get(), contains(thursdayFlight));
    }

    @Test
    void findFlightByDateReturnsEmptyWhenNoFlightsOperateOnTargetDay() throws ExecutionException, InterruptedException {
        Flight sundayFlight = new Flight(LocalTime.of(9, 0), "Tobago", "TAB", "VS097", List.of(DayOfWeek.SUNDAY));

        when(flightInfoRepository.findAll())
                .thenReturn(completedFuture(Optional.of(List.of(sundayFlight))));

        // 2026-12-09 is a Wednesday
        Optional<List<Flight>> result = service.findFlightByDate(LocalDate.of(2026, 12, 9))
                .toCompletableFuture()
                .get();

        assertThat(result.isEmpty(), equalTo(true));
    }

    @Test
    void findFlightByDateReturnsEmptyWhenRepositoryReturnsEmpty() throws ExecutionException, InterruptedException {
        when(flightInfoRepository.findAll()).thenReturn(completedFuture(Optional.empty()));

        Optional<List<Flight>> result = service.findFlightByDate(LocalDate.of(2026, 12, 8))
                .toCompletableFuture()
                .get();

        assertThat(result.isEmpty(), equalTo(true));
    }

    @Test
    void findFlightByDateRejectsNullDate() {
        assertThrows(NullPointerException.class, () -> service.findFlightByDate(null));
    }
}