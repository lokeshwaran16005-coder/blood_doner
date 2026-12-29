package web;

import java.util.List;
import java.util.Map;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

@Controller
public class PageController {
    private final RestClient api;
    public PageController(@Value("${backend.url}") String url) { api = RestClient.create(url); }

    @GetMapping("/")
    public String home(@RequestParam(defaultValue = "") String group, Model model) {
        List<Map<String, Object>> donors = api.get().uri("/api/donors").retrieve()
                .body(new ParameterizedTypeReference<List<Map<String, Object>>>() {});
        if (!group.isEmpty()) {
            donors = donors.stream().filter(d -> group.equals(d.get("bloodGroup"))).toList();
        }
        model.addAttribute("donors", donors);
        model.addAttribute("groups", List.of("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"));
        model.addAttribute("group", group);
        return "index";
    }

    @PostMapping("/add")
    public String add(@RequestParam Map<String, String> donor) {
        api.post().uri("/api/donors").body(donor).retrieve().toBodilessEntity();
        return "redirect:/";
    }

    @PostMapping("/toggle")
    public String toggle(@RequestParam long id) {
        api.post().uri("/api/donors/{id}/toggle", id).retrieve().toBodilessEntity();
        return "redirect:/";
    }
}