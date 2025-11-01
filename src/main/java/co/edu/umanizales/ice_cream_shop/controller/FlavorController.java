package co.edu.umanizales.ice_cream_shop.controller;

import co.edu.umanizales.ice_cream_shop.model.Flavor;
import co.edu.umanizales.ice_cream_shop.service.FlavorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/flavors")
public class FlavorController {

    private final FlavorService flavorService;

    public FlavorController(FlavorService flavorService) {
        this.flavorService = flavorService;
    }

    @GetMapping
    public List<Flavor> list() {
        return flavorService.list();
    }

    @GetMapping("/{id}")
    public Flavor get(@PathVariable String id) {
        return flavorService.get(id);
    }

    @PostMapping
    public ResponseEntity<Flavor> create(@Valid @RequestBody Flavor flavor) {
        Flavor created = flavorService.create(flavor);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public Flavor update(@PathVariable String id, @Valid @RequestBody Flavor flavor) {
        return flavorService.update(id, flavor);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        flavorService.delete(id);
    }
}
