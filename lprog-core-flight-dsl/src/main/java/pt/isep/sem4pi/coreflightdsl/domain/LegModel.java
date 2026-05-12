package pt.isep.sem4pi.coreflightdsl.domain;

import java.util.List;
import java.util.Optional;

public record LegModel(
        String departureAirport,
        String arrivalAirport,
        RouteModel route,
        List<SegmentModel> segments,
        FuelModel fuel,
        Optional<String> departureTimeRaw) {

    public LegModel {
        segments = List.copyOf(segments);
    }
}
