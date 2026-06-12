package dev.sorokin.api.http.order;

import java.util.Set;

public record CreateOrderRequestDto(
    Set<OrderItemRequestDto> items,
    Long customerId,
    String address
) {}
