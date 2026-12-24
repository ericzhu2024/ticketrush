package com.ticketrush.order;

import java.util.UUID;

public record OrderResponse(UUID orderId, long eventId, long seatId) {}
