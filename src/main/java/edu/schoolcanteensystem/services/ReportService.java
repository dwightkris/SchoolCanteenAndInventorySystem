package edu.schoolcanteensystem.services;


import edu.schoolcanteensystem.storage.OrderRepository;
import edu.schoolcanteensystem.storage.OrderItemRepository;
import edu.schoolcanteensystem.storage.ProductRepository;

import java.time.*;

public class ReportService {
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;

    //Constructor
    public ReportService(OrderRepository orderRepository, OrderItemRepository orderItemRepository, ProductRepository productRepository) {
        this.orderItemRepository = orderItemRepository;
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    //Getting total sales method
    public double getTotalSales() {
        double totalSales = 0;

        for (var order : orderRepository.readOrderList()) {
            totalSales += order.getTotalAmount();
        }
        return totalSales;
    }

    //getting total orders
    public int getTotalOrders() {
        return orderRepository.readOrderList().size();
    }

    //Getting daily sales
    public double getDailySales(LocalDateTime date) {
        if (date == null) {
            return 0;
        }
        double dailySales = 0;

        for (var order : orderRepository.readOrderList()) {
            if (order.getOrderDate().toLocalDate().equals(date)) {
                dailySales += order.getTotalAmount();
            }
        }
        return dailySales;
    }

}
