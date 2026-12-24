package com.ticketrush.order;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public OrderResponse create(CreateOrderRequest request) {
        // TODO 2
        UUID orderId = UUID.randomUUID();
        try {
            orderRepository.insert(orderId, request.eventId(), request.seatId(), request.userId());
        } catch (DuplicateKeyException e) {
            throw new SeatAlreadyTakenException();
        } catch (DataIntegrityViolationException e) {
            throw new SeatNotFoundException();
        }
        return new OrderResponse(orderId, request.eventId(), request.seatId());
    }
}
