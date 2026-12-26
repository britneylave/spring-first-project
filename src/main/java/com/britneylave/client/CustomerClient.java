package com.britneylave.client;

import java.util.Optional;

public interface CustomerClient {
    CustomerProfile findById(String customerId);

    record CustomerProfile(String customerId, String email) {}
}
