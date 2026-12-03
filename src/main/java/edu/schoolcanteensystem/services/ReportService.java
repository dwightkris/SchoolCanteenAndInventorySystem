package edu.schoolcanteensystem.services;


import edu.schoolcanteensystem.models.Product;
import edu.schoolcanteensystem.storage.OrderRepository;
import edu.schoolcanteensystem.storage.OrderItemRepository;
import edu.schoolcanteensystem.storage.ProductRepository;

import java.time.*;
import java.util.*;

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
    public double getDailySales(LocalDate date) {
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
    //getting inventory summary
    public List<Product> getInventorySummary() {
        return productRepository.readProductsList();
    }

    //Getting low stock report
    public List<Product> getLowStockReport() {
        List <Product> lowStockProducts = new ArrayList<>();

        for (var product : productRepository.readProductsList()) {
            if (product.getStockQuantity() <= product.getMinimumStock()) {
                lowStockProducts.add(product);
            }
        }
        return lowStockProducts;


    }

}
