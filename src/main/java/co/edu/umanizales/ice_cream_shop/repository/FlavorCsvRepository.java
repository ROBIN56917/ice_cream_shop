package co.edu.umanizales.ice_cream_shop.repository;

import co.edu.umanizales.ice_cream_shop.model.Flavor;
import co.edu.umanizales.ice_cream_shop.util.CsvUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

@Repository
public class FlavorCsvRepository {
    private final Path filePath;
    private static final String HEADER = "id,name,price,available";

    public FlavorCsvRepository(@Value("${data.flavors.path}") String flavorsPath) {
        this.filePath = Paths.get(flavorsPath);
    }

    public List<Flavor> findAll() {
        try {
            List<String[]> rows = CsvUtils.readAll(filePath);
            return rows.stream().map(this::toFlavor).collect(Collectors.toList());
        } catch (IOException e) {
            throw new RuntimeException("Error reading flavors CSV", e);
        }
    }

    public Optional<Flavor> findById(String id) {
        return findAll().stream().filter(f -> f.getId().equals(id)).findFirst();
    }

    public Flavor save(Flavor flavor) {
        List<Flavor> all = findAll();
        if (flavor.getId() == null || flavor.getId().isBlank()) {
            flavor.setId(UUID.randomUUID().toString());
        }
        boolean exists = all.stream().anyMatch(f -> f.getId().equals(flavor.getId()));
        if (exists) {
            throw new IllegalArgumentException("Flavor with id already exists: " + flavor.getId());
        }
        all.add(flavor);
        writeAll(all);
        return flavor;
    }

    public Flavor update(String id, Flavor flavor) {
        List<Flavor> all = findAll();
        boolean found = false;
        for (int i = 0; i < all.size(); i++) {
            if (Objects.equals(all.get(i).getId(), id)) {
                flavor.setId(id);
                all.set(i, flavor);
                found = true;
                break;
            }
        }
        if (!found) {
            throw new NoSuchElementException("Flavor not found: " + id);
        }
        writeAll(all);
        return flavor;
    }

    public void delete(String id) {
        List<Flavor> all = findAll();
        boolean removed = all.removeIf(f -> Objects.equals(f.getId(), id));
        if (!removed) {
            throw new NoSuchElementException("Flavor not found: " + id);
        }
        writeAll(all);
    }

    private void writeAll(List<Flavor> flavors) {
        List<String[]> rows = flavors.stream().map(this::fromFlavor).collect(Collectors.toList());
        try {
            CsvUtils.writeAll(filePath, HEADER, rows);
        } catch (IOException e) {
            throw new RuntimeException("Error writing flavors CSV", e);
        }
    }

    private Flavor toFlavor(String[] cols) {
        // Expecting: id,name,price,available
        String id = get(cols, 0);
        String name = get(cols, 1);
        Integer price = parseInt(get(cols, 2));
        Boolean available = parseBool(get(cols, 3));
        return new Flavor(id, name, price, available);
    }

    private String[] fromFlavor(Flavor f) {
        return new String[]{
                safe(f.getId()),
                safe(f.getName()),
                String.valueOf(Optional.ofNullable(f.getPrice()).orElse(0)),
                String.valueOf(Optional.ofNullable(f.getAvailable()).orElse(Boolean.FALSE))
        };
    }

    private static String get(String[] cols, int idx) { return idx < cols.length ? cols[idx].trim() : ""; }
    private static String safe(String v) { return v == null ? "" : v; }
    private static Integer parseInt(String v) { try { return Integer.parseInt(v); } catch (Exception e) { return 0; } }
    private static Boolean parseBool(String v) { return "true".equalsIgnoreCase(v) || "1".equals(v); }
}
