package com.oms.order.dao;

import com.oms.order.model.Order;
import com.oms.order.model.OrderStatus;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Repository
public class OrderDao {

    private final Map<String, Order> orderStore = new ConcurrentHashMap<>();

    public Order save(Order order) {
        orderStore.put(order.getOrderId(), order);
        return order;
    }

    public Optional<Order> findById(String orderId) {
        return Optional.ofNullable(orderStore.get(orderId));
    }

    public List<Order> findAll() {
        return new ArrayList<>(orderStore.values());
    }

    public List<Order> findByStatus(OrderStatus status) {
        return orderStore.values().stream()
                .filter(order -> order.getStatus() == status)
                .collect(Collectors.toList());
    }

    public List<Order> findByCustomerId(String customerId) {
        return orderStore.values().stream()
                .filter(order -> order.getCustomerId().equals(customerId))
                .collect(Collectors.toList());
    }

    public boolean deleteById(String orderId) {
        return orderStore.remove(orderId) != null;
    }

    public long count() {
        return orderStore.size();
    }
}