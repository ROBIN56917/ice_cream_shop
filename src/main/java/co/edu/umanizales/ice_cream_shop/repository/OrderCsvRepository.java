package co.edu.umanizales.ice_cream_shop.repository;

import co.edu.umanizales.ice_cream_shop.model.Order;
import co.edu.umanizales.ice_cream_shop.util.CsvUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

@Repository
public class OrderCsvRepository {
    private final Path filePath;
    private static final String HEADER = "id,flavorId,employeeId,quantity,tip";

    public OrderCsvRepository(@Value("${data.orders.path}") String ordersPath) {
        this.filePath = Paths.get(ordersPath);
    }

    public List<Order> findAll() {
        try {
            List<String[]> rows = CsvUtils.readAll(filePath);
            return rows.stream().map(this::toOrder).collect(Collectors.toList());
        } catch (IOException e) {
            throw new RuntimeException("Error reading orders CSV", e);
        }
    }

    public Optional<Order> findById(String id) {
        return findAll().stream().filter(o -> o.getId().equals(id)).findFirst();
    }

    public Order save(Order order) {
        List<Order> all = findAll();
        if (order.getId() == null || order.getId().isBlank()) {
            order.setId(UUID.randomUUID().toString());
        }
        boolean exists = all.stream().anyMatch(o -> o.getId().equals(order.getId()));
        if (exists) {
            throw new IllegalArgumentException("Order with id already exists: " + order.getId());
        }
        all.add(order);
        writeAll(all);
        return order;
    }

    public Order update(String id, Order order) {
        List<Order> all = findAll();
        boolean found = false;
        for (int i = 0; i < all.size(); i++) {
            if (Objects.equals(all.get(i).getId(), id)) {
                order.setId(id);
                all.set(i, order);
                found = true;
                break;
            }
        }
        if (!found) {
            throw new NoSuchElementException("Order not found: " + id);
        }
        writeAll(all);
        return order;
    }

    public void delete(String id) {
        List<Order> all = findAll();
        boolean removed = all.removeIf(o -> Objects.equals(o.getId(), id));
        if (!removed) {
            throw new NoSuchElementException("Order not found: " + id);
        }
        writeAll(all);
    }

    private void writeAll(List<Order> orders) {
        List<String[]> rows = orders.stream().map(this::fromOrder).collect(Collectors.toList());
        try {
            CsvUtils.writeAll(filePath, HEADER, rows);
        } catch (IOException e) {
            throw new RuntimeException("Error writing orders CSV", e);
        }
    }

    private Order toOrder(String[] cols) {
        String id = get(cols, 0);
        String flavorId = get(cols, 1);
        String employeeId = get(cols, 2);
        Integer quantity = parseInt(get(cols, 3));
        Integer tip = parseInt(get(cols, 4));
        return new Order(id, flavorId, employeeId, quantity, tip);
    }

    private String[] fromOrder(Order o) {
        return new String[]{
                safe(o.getId()),
                safe(o.getFlavorId()),
                safe(o.getEmployeeId()),
                String.valueOf(Optional.ofNullable(o.getQuantity()).orElse(1)),
                String.valueOf(Optional.ofNullable(o.getTip()).orElse(0))
        };
    }

    private static String get(String[] cols, int idx) { return idx < cols.length ? cols[idx].trim() : ""; }
    private static String safe(String v) { return v == null ? "" : v; }
    private static Integer parseInt(String v) { try { return Integer.parseInt(v); } catch (Exception e) { return 0; } }
}
