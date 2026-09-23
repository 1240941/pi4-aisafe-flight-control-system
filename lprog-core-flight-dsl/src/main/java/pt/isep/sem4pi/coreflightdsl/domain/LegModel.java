package pt.isep.sem4pi.coreflightdsl.domain;

import java.util.List;
import java.util.Optional;

public record LegModel(
        String departureAirport,
        String arrivalAirport,
        RouteModel route,
        List<ProfileRow> climbProfile,
        List<ProfileRow> descendProfile,
        Optional<DimensionalValue> cruiseSpeed,
        List<SegmentModel> segments,
        FuelModel fuel) {

    public LegModel {
        climbProfile = List.copyOf(climbProfile);
        descendProfile = List.copyOf(descendProfile);
        segments = List.copyOf(segments);
    }
}
