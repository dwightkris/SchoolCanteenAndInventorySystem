package edu.schoolcanteensystem.services;

import edu.schoolcanteensystem.models.Order;
import edu.schoolcanteensystem.storage.OrderRepository;

import java.util.*;
import java.time.*;

public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    //Adds a new order method
    public boolean addOrder(Order order) {
        return orderRepository.addOrder(order);
    }

    //Retrieves all orders
    public List<Order> getAllOrder() {
        return orderRepository.readOrderList();
    }

    //retrieves order by Id
    public boolean getOrderById(String orderId) {
        return orderRepository.findOrderById(orderId);
    }

    //Update an order's total amount
    public boolean updateOrder(String orderId, double newTotalAmount) {
        return orderRepository.updateOrder(orderId, newTotalAmount);
    }

    //deletes an order
    public boolean deleteOrder(String orderId) {
        return orderRepository.deleteOrder(orderId);
    }

    //Retrieves order from a specific date
    public List<Order> getOrdersByDate(LocalDateTime date) {
        List<Order> results = new ArrayList<>();

        if (date == null) {
            return results;
        }

        for (Order order : orderRepository.readOrderList()) {
            if (order.getOrderDate().toLocalDate().equals(date)) {
                results.add(order);
            }
        }
        return results;
    }
}
