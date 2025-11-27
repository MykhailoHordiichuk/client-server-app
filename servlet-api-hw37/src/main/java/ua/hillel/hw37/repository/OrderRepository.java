package ua.hillel.hw37.repository;

import ua.hillel.hw37.model.Order;

import java.util.*;

public class OrderRepository {

    private final Map<Long, Order> storage = new HashMap<>();
    private long idSequence = 1L;

    // CREATE
    public Order save(Order order) {
        if (order.getId() == null) {
            order.setId(idSequence++);
        }
        storage.put(order.getId(), order);
        return order;
    }

    // READ by id
    public Order findById(Long id) {
        return storage.get(id);
    }

    // READ all
    public List<Order> findAll() {
        return new ArrayList<>(storage.values());
    }

    // UPDATE (replace)
    public Order update(Long id, Order updatedOrder) {
        if (!storage.containsKey(id)) {
            return null;
        }

        updatedOrder.setId(id);
        storage.put(id, updatedOrder);
        return updatedOrder;
    }

    // DELETE
    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }
}