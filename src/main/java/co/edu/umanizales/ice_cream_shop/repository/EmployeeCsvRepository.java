package co.edu.umanizales.ice_cream_shop.repository;

import co.edu.umanizales.ice_cream_shop.model.Employee;
import co.edu.umanizales.ice_cream_shop.util.CsvUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

@Repository
public class EmployeeCsvRepository {
    private final Path filePath;
    private static final String HEADER = "id,firstName,lastName,email,role";

    public EmployeeCsvRepository(@Value("${data.employees.path}") String employeesPath) {
        this.filePath = Paths.get(employeesPath);
    }

    public List<Employee> findAll() {
        try {
            List<String[]> rows = CsvUtils.readAll(filePath);
            return rows.stream().map(this::toEmployee).collect(Collectors.toList());
        } catch (IOException e) {
            throw new RuntimeException("Error reading employees CSV", e);
        }
    }

    public Optional<Employee> findById(String id) {
        return findAll().stream().filter(e -> e.getId().equals(id)).findFirst();
    }

    public Employee save(Employee employee) {
        List<Employee> all = findAll();
        if (employee.getId() == null || employee.getId().isBlank()) {
            employee.setId(UUID.randomUUID().toString());
        }
        boolean exists = all.stream().anyMatch(e -> e.getId().equals(employee.getId()));
        if (exists) {
            throw new IllegalArgumentException("Employee with id already exists: " + employee.getId());
        }
        all.add(employee);
        writeAll(all);
        return employee;
    }

    public Employee update(String id, Employee employee) {
        List<Employee> all = findAll();
        boolean found = false;
        for (int i = 0; i < all.size(); i++) {
            if (Objects.equals(all.get(i).getId(), id)) {
                employee.setId(id);
                all.set(i, employee);
                found = true;
                break;
            }
        }
        if (!found) {
            throw new NoSuchElementException("Employee not found: " + id);
        }
        writeAll(all);
        return employee;
    }

    public void delete(String id) {
        List<Employee> all = findAll();
        boolean removed = all.removeIf(e -> Objects.equals(e.getId(), id));
        if (!removed) {
            throw new NoSuchElementException("Employee not found: " + id);
        }
        writeAll(all);
    }

    private void writeAll(List<Employee> employees) {
        List<String[]> rows = employees.stream().map(this::fromEmployee).collect(Collectors.toList());
        try {
            CsvUtils.writeAll(filePath, HEADER, rows);
        } catch (IOException e) {
            throw new RuntimeException("Error writing employees CSV", e);
        }
    }

    private Employee toEmployee(String[] cols) {
        String id = get(cols, 0);
        String firstName = get(cols, 1);
        String lastName = get(cols, 2);
        String email = get(cols, 3);
        String role = get(cols, 4);
        return new Employee(id, firstName, lastName, email, role);
    }

    private String[] fromEmployee(Employee e) {
        return new String[]{
                safe(e.getId()),
                safe(e.getFirstName()),
                safe(e.getLastName()),
                safe(e.getEmail()),
                safe(e.getRole())
        };
    }

    private static String get(String[] cols, int idx) { return idx < cols.length ? cols[idx].trim() : ""; }
    private static String safe(String v) { return v == null ? "" : v; }
}
