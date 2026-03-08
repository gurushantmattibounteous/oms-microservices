package com.oms.order.service;

import com.oms.order.config.OrderLogger;
import org.springframework.cloud.openfeign.EnableFeignClients;
import com.oms.order.dao.OrderDao;
import com.oms.order.dto.CreateOrderRequest;
import com.oms.order.dto.OrderResponse;
import com.oms.order.exception.InvalidOrderException;
import com.oms.order.exception.OrderNotFoundException;
import com.oms.order.model.Order;
import com.oms.order.model.OrderStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.stream.Collectors;

@Service
@EnableFeignClients
public class OrderService {

    private final OrderDao orderDao;
    private final ExecutorService executorService;
    private final OrderLogger orderLogger;

    public OrderService(OrderDao orderDao,
                        ExecutorService executorService,
                        OrderLogger orderLogger) {
        this.orderDao = orderDao;
        this.executorService = executorService;
        this.orderLogger = orderLogger;
    }

    public OrderResponse placeOrder(CreateOrderRequest request) {
        validateRequest(request);

        Order order = Order.create(
                request.getCustomerId(),
                request.getSymbol(),
                request.getType(),
                request.getQuantity(),
                request.getPrice()
        );

        orderDao.save(order);
        orderLogger.log("ORDER_CREATED", order);

        CompletableFuture.runAsync(() -> processOrder(order.getOrderId()), executorService);

        return OrderResponse.from(order);
    }

    private void processOrder(String orderId) {
        Order order = orderDao.findById(orderId)
                .orElse(null);

        if (order == null) {
            System.out.println("[Worker-" + Thread.currentThread().getName() +
                    "] Order " + orderId + " no longer exists, skipping.");
            return;
        }

        if (order.getStatus() == OrderStatus.CANCELLED) {
            return;
        }

        try {
            order.setStatus(OrderStatus.PROCESSING);
            order.setUpdatedAt(LocalDateTime.now());
            orderDao.save(order);
            orderLogger.log("ORDER_PROCESSING", order);

            System.out.println("[Worker-" + Thread.currentThread().getName() +
                    "] Processing order: " + orderId);

            Thread.sleep(1500);

            if (Math.random() < 0.10) {
                throw new RuntimeException("Simulated processing failure (payment gateway timeout)");
            }

            order.setStatus(OrderStatus.COMPLETED);
            order.setUpdatedAt(LocalDateTime.now());
            order.setNotes("Processed successfully by thread: " + Thread.currentThread().getName());
            orderDao.save(order);
            orderLogger.log("ORDER_COMPLETED", order);

            System.out.println("[Worker-" + Thread.currentThread().getName() +
                    "] Completed order: " + orderId);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            order.setStatus(OrderStatus.FAILED);
            order.setNotes("Processing interrupted: " + e.getMessage());
            order.setUpdatedAt(LocalDateTime.now());
            orderDao.save(order);
            orderLogger.log("ORDER_FAILED", order);

        } catch (Exception e) {
            order.setStatus(OrderStatus.FAILED);
            order.setNotes("Processing failed: " + e.getMessage());
            order.setUpdatedAt(LocalDateTime.now());
            orderDao.save(order);
            orderLogger.log("ORDER_FAILED", order);

            System.err.println("[Worker-" + Thread.currentThread().getName() +
                    "] Order FAILED: " + orderId + " | " + e.getMessage());
        }
    }

    public OrderResponse getOrder(String orderId) {
        Order order = orderDao.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
        return OrderResponse.from(order);
    }

    public List<OrderResponse> getAllOrders() {
        return orderDao.findAll().stream()
                .map(OrderResponse::from)
                .collect(Collectors.toList());
    }

    public List<OrderResponse> getOrdersByStatus(OrderStatus status) {
        return orderDao.findByStatus(status).stream()
                .map(OrderResponse::from)
                .collect(Collectors.toList());
    }

    public List<OrderResponse> getOrdersByCustomer(String customerId) {
        return orderDao.findByCustomerId(customerId).stream()
                .map(OrderResponse::from)
                .collect(Collectors.toList());
    }

    public OrderResponse cancelOrder(String orderId) {
        Order order = orderDao.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new InvalidOrderException(
                    "Cannot cancel order in status: " + order.getStatus() +
                            ". Only PENDING orders can be cancelled.");
        }

        order.setStatus(OrderStatus.CANCELLED);
        order.setUpdatedAt(LocalDateTime.now());
        order.setNotes("Cancelled by user");
        orderDao.save(order);
        orderLogger.log("ORDER_CANCELLED", order);

        return OrderResponse.from(order);
    }

    private void validateRequest(CreateOrderRequest req) {
        if (req.getCustomerId() == null || req.getCustomerId().isBlank()) {
            throw new InvalidOrderException("customerId is required");
        }
        if (req.getSymbol() == null || req.getSymbol().isBlank()) {
            throw new InvalidOrderException("symbol is required");
        }
        if (req.getType() == null) {
            throw new InvalidOrderException("type is required (BUY or SELL)");
        }
        if (req.getQuantity() <= 0) {
            throw new InvalidOrderException("quantity must be greater than 0, got: " + req.getQuantity());
        }
        if (req.getPrice() <= 0) {
            throw new InvalidOrderException("price must be greater than 0, got: " + req.getPrice());
        }
    }
}