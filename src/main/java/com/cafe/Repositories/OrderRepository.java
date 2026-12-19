package com.cafe.Repositories;

import com.cafe.Classes.*;
import com.cafe.Controllers.AppData;
import com.cafe.Users.Cashier;
import com.cafe.Users.Customer;

import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;


public class OrderRepository extends BaseRepository {
    public OrderRepository() throws SQLException {
        super();
    }


    public void addOrder(Orders order) throws SQLException {

        if (order == null) {
            throw new IllegalArgumentException("Order cannot be null");
        }

        String orderSQL = """
        INSERT INTO orders
        (customer_id, cashier_id, statuss, order_method, notes)
        VALUES (?, ?, ?, ?, ?)
        """;

        String itemSQL = """
        INSERT INTO order_items
        (order_id, product_id, quantity, unit_price)
        VALUES (?, ?, ?, ?)
        """;

        try {
            connection.setAutoCommit(false);

            try (PreparedStatement ps = connection.prepareStatement(
                    orderSQL, Statement.RETURN_GENERATED_KEYS)) {

                if (order.getCustomer() != null) {
                    ps.setInt(1, order.getCustomer().getUserId());
                } else {
                    ps.setNull(1, Types.INTEGER);
                }
                if (order.getCashier() != null) {
                    ps.setInt(2, order.getCashier().getUserId());
                } else {
                    ps.setNull(2, Types.INTEGER);
                }
                ps.setString(3, order.getStatus().name());
                ps.setString(4, order.getMethod().name());
                ps.setString(5, order.getNotes());

                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (!rs.next()) {
                        throw new SQLException("Failed to generate order ID");
                    }
                    order.setOrderid(rs.getInt(1));
                }
            }
            try (PreparedStatement ps = connection.prepareStatement(itemSQL)) {
                for (OrderItems item : order.getItems()) {
                    ps.setInt(1, order.getOrderid());
                    ps.setInt(2, item.getProduct().getProductId());
                    ps.setInt(3, item.getQuantity());
                    ps.setBigDecimal(4, item.getItemPrice());

                    ps.addBatch();
                }
                ps.executeBatch();
            }
            connection.commit();
        } catch (SQLException ex) {
            connection.rollback();
            throw ex;

        } finally {
            connection.setAutoCommit(true);
        }
    }


    public boolean removeOrder(int orderId) {
        String Isql = "DELETE FROM order_items WHERE order_id = ?";
        String sql = "DELETE FROM orders WHERE order_id = ?";

        int check;
        try {
            connection.setAutoCommit(false);
            try(PreparedStatement Ips=connection.prepareStatement(Isql)) {
                Ips.setInt(1, orderId);
                Ips.executeUpdate();

            }

            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setInt(1, orderId);
                check = ps.executeUpdate();

            }
            if (check==0){
                connection.rollback();
                return false;
            }
            connection.commit();
            return true;

        } catch (SQLException e) {

            try {
                connection.rollback();
            } catch (SQLException rollbackError) {
                e.addSuppressed(rollbackError);
            }

            throw new RuntimeException("Failed to remove order", e);

        } finally {

            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                throw new RuntimeException("Failed to reset AutoCommit", e);
            }
        }
    }

    private Customer findCustomerById(int customerId) {
        for (Customer customer : AppData.customer) {
            if (customer.getUserId() == customerId) {
                return customer;
            }
        }
        return null;
    }

    private Cashier findCashierById(int cashierId) {
        for (Cashier cashier : AppData.cashier) {
            if (cashier.getUserId() == cashierId) {
                return cashier;
            }
        }
        return null;
    }


    private Products findProductById(int productId) {
        for (Products product : AppData.products) {
            if (product.getProductId() == productId) {
                return product;
            }
        }
        return null;
    }

    private void loadOrderItems(Orders order) throws SQLException {

        String sql = """
        SELECT product_id, quantity, unit_price
        FROM order_items
        WHERE order_id = ?
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, order.getOrderid());

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Products product = findProductById(
                            rs.getInt("product_id")
                    );

                    if (product == null) {
                        throw new SQLException("Product not found");
                    }

                    OrderItems item = new OrderItems(
                            product,
                            rs.getInt("quantity"),
                            rs.getBigDecimal("unit_price")
                    );

                    order.addLoadedItem(item);
                }
            }
        }
    }

    public ArrayList<Orders> getAllOrders() {
        ArrayList<Orders> orders = new ArrayList<>();
        String sql = "SELECT * FROM orders";

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int orderId = rs.getInt("order_id");
                int customerId = rs.getInt("customer_id");
                Customer customer = rs.wasNull() ? null : findCustomerById(customerId);
                int cashierId = rs.getInt("cashier_id");
                Cashier cashier = rs.wasNull() ? null : findCashierById(cashierId);

                Orders order = new Orders(
                        orderId,
                        customer,
                        cashier,
                        OrderMethod.valueOf(rs.getString("order_method")),
                        rs.getString("notes")
                );
                order.setOrderDate(
                        rs.getTimestamp("created_at").toLocalDateTime()
                );
                order.setStatusFromDatabase(
                        OrderStatus.valueOf(rs.getString("statuss"))
                );

                loadOrderItems(order);
                orders.add(order);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to retrieve orders", e);
        }
        return orders;
    }

    public void updateOrderStatus(int orderId, OrderStatus status) throws SQLException {
        if (status == null) {
            throw new IllegalArgumentException("Order status cannot be null");
        }
        String sql = "UPDATE orders SET statuss = ? WHERE order_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, orderId);
            ps.executeUpdate();
        }
    }
}
