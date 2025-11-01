package co.edu.umanizales.ice_cream_shop.service;

import co.edu.umanizales.ice_cream_shop.model.Employee;
import co.edu.umanizales.ice_cream_shop.repository.EmployeeCsvRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class EmployeeService {
    private final EmployeeCsvRepository repository;

    public EmployeeService(EmployeeCsvRepository repository) {
        this.repository = repository;
    }

    public List<Employee> list() { return repository.findAll(); }

    public Employee get(String id) {
        return repository.findById(id).orElseThrow(() -> new NoSuchElementException("Employee not found: " + id));
    }

    public Employee create(Employee employee) {
        validate(employee);
        return repository.save(employee);
    }

    public Employee update(String id, Employee employee) {
        validate(employee);
        return repository.update(id, employee);
    }

    public void delete(String id) { repository.delete(id); }

    private void validate(Employee e) {
        if (e.getFirstName() == null || e.getFirstName().isBlank()) {
            throw new IllegalArgumentException("firstName is required");
        }
        if (e.getLastName() == null || e.getLastName().isBlank()) {
            throw new IllegalArgumentException("lastName is required");
        }
        if (e.getEmail() == null || e.getEmail().isBlank()) {
            throw new IllegalArgumentException("email is required");
        }
        if (e.getRole() == null || e.getRole().isBlank()) {
            throw new IllegalArgumentException("role is required");
        }
    }
}
