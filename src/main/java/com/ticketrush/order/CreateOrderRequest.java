package com.ticketrush.order;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateOrderRequest(
        @NotNull Long eventId,
        @NotNull Long seatId,
        @NotBlank String userId) {}
