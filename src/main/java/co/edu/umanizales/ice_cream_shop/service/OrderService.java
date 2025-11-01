package co.edu.umanizales.ice_cream_shop.service;

import co.edu.umanizales.ice_cream_shop.model.Order;
import co.edu.umanizales.ice_cream_shop.repository.EmployeeCsvRepository;
import co.edu.umanizales.ice_cream_shop.repository.FlavorCsvRepository;
import co.edu.umanizales.ice_cream_shop.repository.OrderCsvRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class OrderService {
    private final OrderCsvRepository orderRepository;
    private final FlavorCsvRepository flavorRepository;
    private final EmployeeCsvRepository employeeRepository;

    public OrderService(OrderCsvRepository orderRepository,
                        FlavorCsvRepository flavorRepository,
                        EmployeeCsvRepository employeeRepository) {
        this.orderRepository = orderRepository;
        this.flavorRepository = flavorRepository;
        this.employeeRepository = employeeRepository;
    }

    public List<Order> list() { return orderRepository.findAll(); }

    public Order get(String id) {
        return orderRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Order not found: " + id));
    }

    public Order create(Order order) {
        validate(order);
        ensureRefs(order);
        return orderRepository.save(order);
    }

    public Order update(String id, Order order) {
        validate(order);
        ensureRefs(order);
        return orderRepository.update(id, order);
    }

    public void delete(String id) { orderRepository.delete(id); }

    private void validate(Order o) {
        if (o.getFlavorId() == null || o.getFlavorId().isBlank()) {
            throw new IllegalArgumentException("flavorId is required");
        }
        if (o.getEmployeeId() == null || o.getEmployeeId().isBlank()) {
            throw new IllegalArgumentException("employeeId is required");
        }
        if (o.getQuantity() == null || o.getQuantity() < 1) {
            throw new IllegalArgumentException("quantity must be >= 1");
        }
        if (o.getTip() == null || o.getTip() < 0) {
            throw new IllegalArgumentException("tip must be >= 0");
        }
    }

    private void ensureRefs(Order o) {
        flavorRepository.findById(o.getFlavorId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid flavorId: " + o.getFlavorId()));
        employeeRepository.findById(o.getEmployeeId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid employeeId: " + o.getEmployeeId()));
    }
}
