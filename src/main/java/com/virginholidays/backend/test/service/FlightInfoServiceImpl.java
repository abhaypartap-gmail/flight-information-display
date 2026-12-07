package com.virginholidays.backend.test.service;

import com.virginholidays.backend.test.api.Flight;
import com.virginholidays.backend.test.repository.FlightInfoRepository;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletionStage;
import org.springframework.stereotype.Service;

/**
 * The service implementation of FlightInfoService
 *
 * @author Geoff Perks
 */
@Service
public class FlightInfoServiceImpl implements FlightInfoService {

    private static final Comparator<Flight> CHRONOLOGICAL_ORDER = Comparator
            .comparing(Flight::departureTime)
            .thenComparing(Flight::flightNo)
            .thenComparing(Flight::iata);

    private final FlightInfoRepository flightInfoRepository;

    /**
     * The constructor
     *
     * @param flightInfoRepository the flightInfoRepository
     */
    public FlightInfoServiceImpl(FlightInfoRepository flightInfoRepository) {
        this.flightInfoRepository = flightInfoRepository;
    }

    @Override
    public CompletionStage<Optional<List<Flight>>> findFlightByDate(LocalDate outboundDate) {
        Objects.requireNonNull(outboundDate, "outboundDate must not be null");
        DayOfWeek targetDay = outboundDate.getDayOfWeek();

        return flightInfoRepository.findAll().thenApply(maybeFlights ->
                maybeFlights.flatMap(flights -> {
                    List<Flight> matchingFlights = flights.stream()
                            .filter(flight -> flight.days() != null && flight.days().contains(targetDay))
                            .sorted(CHRONOLOGICAL_ORDER)
                            .toList();

                    return matchingFlights.isEmpty()
                            ? Optional.empty()
                            : Optional.of(matchingFlights);
                })
        );
    }
}
