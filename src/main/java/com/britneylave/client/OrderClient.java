package com.britneylave.client;

import java.util.Optional;
import java.util.UUID;

public interface OrderClient {
    Optional<OrderSummary> findById(UUID orderId);

    record OrderSummary(UUID orderId, String customerId, String warehouseCode, String status) {}
}
