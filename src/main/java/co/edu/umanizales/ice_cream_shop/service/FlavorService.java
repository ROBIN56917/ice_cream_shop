package co.edu.umanizales.ice_cream_shop.service;

import co.edu.umanizales.ice_cream_shop.model.Flavor;
import co.edu.umanizales.ice_cream_shop.repository.FlavorCsvRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class FlavorService {
    private final FlavorCsvRepository repository;

    public FlavorService(FlavorCsvRepository repository) {
        this.repository = repository;
    }

    public List<Flavor> list() {
        return repository.findAll();
    }

    public Flavor get(String id) {
        return repository.findById(id).orElseThrow(() -> new NoSuchElementException("Flavor not found: " + id));
    }

    public Flavor create(Flavor flavor) {
        validate(flavor);
        return repository.save(flavor);
    }

    public Flavor update(String id, Flavor flavor) {
        validate(flavor);
        return repository.update(id, flavor);
    }

    public void delete(String id) {
        repository.delete(id);
    }

    private void validate(Flavor flavor) {
        if (flavor.getName() == null || flavor.getName().isBlank()) {
            throw new IllegalArgumentException("Flavor name is required");
        }
        if (flavor.getPrice() == null || flavor.getPrice() < 0) {
            throw new IllegalArgumentException("Flavor price must be >= 0");
        }
        if (flavor.getAvailable() == null) {
            throw new IllegalArgumentException("Flavor availability is required");
        }
    }
}
