package lib;

import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/donors")
public class DonorController {
    private final DonorRepo repo;
    public DonorController(DonorRepo repo) { this.repo = repo; }

    @GetMapping
    public List<Donor> all() { return repo.findAll(); }

    @PostMapping
    public Donor add(@RequestBody Donor donor) { return repo.save(donor); }

    // mark donor available or not
    @PostMapping("/{id}/toggle")
    public Donor toggle(@PathVariable Long id) {
        Donor b = repo.findById(id).orElseThrow();
        b.setAvailable(!b.isAvailable());
        return repo.save(b);
    }
}