package com.britneylave.service;

import com.britneylave.api.SlotDtos.SlotResponse;
import com.britneylave.client.RouteClient;
import com.britneylave.repository.SlotRepository;
import org.springframework.stereotype.Service;

import java.time.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SlotService {

    private final SlotRepository slotRepository;
    private final RouteClient routeClient;
    private final Clock clock;

    public SlotService(SlotRepository slotRepository, RouteClient routeClient, Clock clock) {
        this.slotRepository = slotRepository;
        this.routeClient = routeClient;
        this.clock = clock;
    }

    public List<SlotResponse> listAvailableSlots(String postcode, LocalDate date) {
        // prReviewHere: change UTC+2 to DST based
        ZoneId zone = ZoneId.of("Europe/Amsterdam");
        OffsetDateTime startTime = date.atStartOfDay().atZone(zone).toOffsetDateTime();
        OffsetDateTime endTime = date.plusDays(1).atStartOfDay().atZone(zone).toOffsetDateTime();
        OffsetDateTime edgeCaseTime = ZonedDateTime.now(clock.withZone(zone)).plusHours(2).toOffsetDateTime();

        var records = slotRepository.findAvailable(postcode, startTime, endTime, edgeCaseTime);
        List<SlotResponse> responses = new ArrayList<>();
        record RouteKey (String warehouseCode, Instant startAt){}
        Map<RouteKey, String> mapOfWindows = new HashMap<>();

        for (var r : records) {
            // prReviewHere: uses map to lessen outcall if duplicate key occurs
            var key = new RouteKey(r.getWarehouseCode(), r.getStartAt().toInstant());
            String window = mapOfWindows.computeIfAbsent(key,
                    k -> routeClient.getEstimatedArrivalWindow(k.warehouseCode, k.startAt));
            responses.add(new SlotResponse(
                    r.getSlotId(),
                    r.getPostcode(),
                    r.getStartAt().toInstant(),
                    r.getEndAt().toInstant(),
                    r.getRemainingCapacity(),
                    window
            ));
        }
        return responses;
    }
}
