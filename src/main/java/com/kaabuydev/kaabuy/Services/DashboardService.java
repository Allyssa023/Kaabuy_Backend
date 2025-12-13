package com.kaabuydev.kaabuy.Services;

import com.kaabuydev.kaabuy.DTO.Dashboard.DashboardStats;
import com.kaabuydev.kaabuy.Models.Customer;
import com.kaabuydev.kaabuy.Models.Order;
import com.kaabuydev.kaabuy.Models.OrderItem;
import com.kaabuydev.kaabuy.Models.Transaction;
import com.kaabuydev.kaabuy.Repositories.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final TransactionRepository transactionRepository;

    public DashboardService(OrderRepository orderRepository,
                           ProductRepository productRepository,
                           CustomerRepository customerRepository,
                           TransactionRepository transactionRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
        this.transactionRepository = transactionRepository;
    }

    // Get complete dashboard statistics
    public DashboardStats getDashboardStats() {
        DashboardStats stats = new DashboardStats();

        // Sales Summary
        stats.setTodaySales(calculateSalesSince(LocalDateTime.now().toLocalDate().atStartOfDay()));
        stats.setWeekSales(calculateSalesSince(LocalDateTime.now().minusDays(7)));
        stats.setMonthSales(calculateSalesSince(LocalDateTime.now().minusDays(30)));
        stats.setTotalSales(calculateTotalSales());

        // Order Counts
        stats.setTodayOrders(orderRepository.countTodayOrders());
        stats.setTotalOrders(orderRepository.count());
        stats.setCompletedOrders(orderRepository.countByStatus("COMPLETED"));
        stats.setCancelledOrders(orderRepository.countByStatus("CANCELLED"));

        // Inventory Summary
        stats.setTotalProducts(productRepository.count());
        stats.setLowStockProducts(productRepository.countLowStock());
        stats.setOutOfStockProducts(productRepository.countOutOfStock());

        // Customer Summary
        stats.setTotalCustomers(customerRepository.count());
        List<Customer> customersWithUtang = customerRepository.findCustomersWithUtang();
        stats.setCustomersWithUtang((long) customersWithUtang.size());
        stats.setTotalUtang(calculateTotalUtang(customersWithUtang));

        // Top Selling Products (top 5)
        stats.setTopProducts(getTopSellingProducts(5));

        // Recent Transactions (last 10)
        stats.setRecentTransactions(getRecentTransactions(10));

        return stats;
    }

    // Get sales summary only
    public Map<String, Object> getSalesSummary() {
        Map<String, Object> summary = new HashMap<>();
        summary.put("todaySales", calculateSalesSince(LocalDateTime.now().toLocalDate().atStartOfDay()));
        summary.put("weekSales", calculateSalesSince(LocalDateTime.now().minusDays(7)));
        summary.put("monthSales", calculateSalesSince(LocalDateTime.now().minusDays(30)));
        summary.put("totalSales", calculateTotalSales());
        return summary;
    }

    // Get inventory alerts
    public Map<String, Object> getInventoryAlerts() {
        Map<String, Object> alerts = new HashMap<>();
        alerts.put("lowStockCount", productRepository.countLowStock());
        alerts.put("outOfStockCount", productRepository.countOutOfStock());
        alerts.put("lowStockProducts", productRepository.findByIsLowStockTrue());
        alerts.put("outOfStockProducts", productRepository.findOutOfStockProducts());
        return alerts;
    }

    // Get utang summary
    public Map<String, Object> getUtangSummary() {
        List<Customer> customersWithUtang = customerRepository.findCustomersWithUtang();
        BigDecimal totalUtang = calculateTotalUtang(customersWithUtang);

        Map<String, Object> summary = new HashMap<>();
        summary.put("customersWithUtang", customersWithUtang.size());
        summary.put("totalUtang", totalUtang);
        return summary;
    }

    // Get sales chart data for different periods
    public List<Map<String, Object>> getSalesChartData(String period) {
        List<Map<String, Object>> chartData = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        switch (period.toLowerCase()) {
            case "today":
                // Hourly data for today
                LocalDateTime startOfDay = now.toLocalDate().atStartOfDay();
                for (int hour = 0; hour < 24; hour++) {
                    LocalDateTime hourStart = startOfDay.plusHours(hour);
                    LocalDateTime hourEnd = hourStart.plusHours(1);
                    BigDecimal sales = calculateSalesBetween(hourStart, hourEnd);

                    Map<String, Object> dataPoint = new HashMap<>();
                    dataPoint.put("label", String.format("%02d:00", hour));
                    dataPoint.put("fullLabel", String.format("%02d:00 - %02d:00", hour, (hour + 1) % 24));
                    dataPoint.put("value", sales);
                    chartData.add(dataPoint);
                }
                break;

            case "week":
                // Daily data for the last 7 days
                for (int i = 6; i >= 0; i--) {
                    LocalDateTime dayStart = now.minusDays(i).toLocalDate().atStartOfDay();
                    LocalDateTime dayEnd = dayStart.plusDays(1);
                    BigDecimal sales = calculateSalesBetween(dayStart, dayEnd);

                    Map<String, Object> dataPoint = new HashMap<>();
                    dataPoint.put("label", dayStart.format(DateTimeFormatter.ofPattern("EEE")));
                    dataPoint.put("fullLabel", dayStart.format(DateTimeFormatter.ofPattern("EEEE, MMM dd")));
                    dataPoint.put("value", sales);
                    chartData.add(dataPoint);
                }
                break;

            case "month":
                // Weekly data for the last 4 weeks
                for (int i = 3; i >= 0; i--) {
                    LocalDateTime weekStart = now.minusWeeks(i).toLocalDate().atStartOfDay();
                    LocalDateTime weekEnd = weekStart.plusWeeks(1);
                    BigDecimal sales = calculateSalesBetween(weekStart, weekEnd);

                    Map<String, Object> dataPoint = new HashMap<>();
                    dataPoint.put("label", "Week " + (4 - i));
                    dataPoint.put("fullLabel", weekStart.format(DateTimeFormatter.ofPattern("MMM dd")) +
                                              " - " + weekEnd.format(DateTimeFormatter.ofPattern("MMM dd")));
                    dataPoint.put("value", sales);
                    chartData.add(dataPoint);
                }
                break;

            case "year":
                // Monthly data for the last 12 months
                for (int i = 11; i >= 0; i--) {
                    LocalDateTime monthStart = now.minusMonths(i).withDayOfMonth(1).toLocalDate().atStartOfDay();
                    LocalDateTime monthEnd = monthStart.plusMonths(1);
                    BigDecimal sales = calculateSalesBetween(monthStart, monthEnd);

                    Map<String, Object> dataPoint = new HashMap<>();
                    dataPoint.put("label", monthStart.format(DateTimeFormatter.ofPattern("MMM")));
                    dataPoint.put("fullLabel", monthStart.format(DateTimeFormatter.ofPattern("MMMM yyyy")));
                    dataPoint.put("value", sales);
                    chartData.add(dataPoint);
                }
                break;

            default:
                throw new IllegalArgumentException("Invalid period: " + period);
        }

        return chartData;
    }

    // ==================== HELPER METHODS ====================

    private BigDecimal calculateSalesSince(LocalDateTime since) {
        List<Order> orders = orderRepository.findCompletedOrdersSince(since);
        return orders.stream()
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calculateSalesBetween(LocalDateTime start, LocalDateTime end) {
        List<Order> orders = orderRepository.findCompletedOrdersSince(start);
        return orders.stream()
                .filter(order -> order.getOrderDate().isBefore(end))
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calculateTotalSales() {
        List<Order> orders = orderRepository.findByStatus("COMPLETED");
        return orders.stream()
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calculateTotalUtang(List<Customer> customers) {
        BigDecimal total = BigDecimal.ZERO;
        for (Customer customer : customers) {
            List<Transaction> transactions = transactionRepository
                    .findByCustomer_CustomerIdOrderByTransactionDateDesc(customer.getCustomerId());

            BigDecimal utang = transactions.stream()
                    .filter(t -> "UTANG".equalsIgnoreCase(t.getPaymentMethod()) ||
                                "CREDIT".equalsIgnoreCase(t.getPaymentMethod()))
                    .map(Transaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal payments = transactions.stream()
                    .filter(t -> "PAYMENT".equalsIgnoreCase(t.getPaymentMethod()))
                    .map(Transaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            total = total.add(utang.subtract(payments));
        }
        return total;
    }

    private List<DashboardStats.TopProduct> getTopSellingProducts(int limit) {
        // Get all completed orders with items
        List<Order> completedOrders = orderRepository.findByStatus("COMPLETED");

        // Aggregate sales by product
        Map<Integer, ProductSalesData> productSales = new HashMap<>();

        for (Order order : completedOrders) {
            if (order.getOrderItems() != null) {
                for (OrderItem item : order.getOrderItems()) {
                    Integer productId = item.getProduct().getProductId();
                    ProductSalesData data = productSales.getOrDefault(productId,
                            new ProductSalesData(productId, item.getProduct().getProductName()));
                    data.addSale(item.getQuantity(), item.getSubtotal());
                    productSales.put(productId, data);
                }
            }
        }

        // Sort by quantity sold and return top N
        return productSales.values().stream()
                .sorted((a, b) -> Long.compare(b.quantitySold, a.quantitySold))
                .limit(limit)
                .map(data -> new DashboardStats.TopProduct(
                        data.productId,
                        data.productName,
                        data.quantitySold,
                        data.totalRevenue))
                .collect(Collectors.toList());
    }

    private List<DashboardStats.RecentTransaction> getRecentTransactions(int limit) {
        List<Transaction> transactions = transactionRepository.findAllByOrderByTransactionDateDesc();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        return transactions.stream()
                .limit(limit)
                .map(t -> new DashboardStats.RecentTransaction(
                        t.getTransactionId(),
                        t.getAmount(),
                        t.getPaymentMethod(),
                        t.getCustomer() != null ? t.getCustomer().getCustomerName() : null,
                        t.getTransactionDate().format(formatter)))
                .collect(Collectors.toList());
    }

    // Helper class for aggregating product sales
    private static class ProductSalesData {
        Integer productId;
        String productName;
        long quantitySold = 0;
        BigDecimal totalRevenue = BigDecimal.ZERO;

        ProductSalesData(Integer productId, String productName) {
            this.productId = productId;
            this.productName = productName;
        }

        void addSale(int quantity, BigDecimal subtotal) {
            this.quantitySold += quantity;
            this.totalRevenue = this.totalRevenue.add(subtotal);
        }
    }
}
