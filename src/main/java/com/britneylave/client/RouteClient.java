package com.britneylave.client;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public interface RouteClient {
    String getEstimatedArrivalWindow(String warehouseCode, Instant slotStartAt);

    // Optional batch method (for fixing the N+1 HTTP loop)
    Map<UUID, String> getEstimatedArrivalWindows(Map<UUID, Instant> slotsById, String warehouseCode);
}
