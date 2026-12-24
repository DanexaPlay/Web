package lab4.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import lab4.model.PointResult;
import lab4.storage.PointStorage;

@Controller
public class StatisticsController {
    private final PointStorage pointStorage;

    public StatisticsController(PointStorage pointStorage) {
        this.pointStorage = pointStorage;
    }

    @GetMapping("/")
    public String showStatistics(Model model) {
        List<PointResult> history = pointStorage.getAll();
        long count = history.size();
        long hits = history.stream().filter(PointResult::isHit).count();
        long misses = count - hits;
        model.addAttribute("count", count);
        model.addAttribute("hits", hits);
        model.addAttribute("misses", misses);
        model.addAttribute("lastClearTime", pointStorage.getLastClearTime());
        return "statistics";
    }

    @PostMapping("/clear")
    public String clear() {
        pointStorage.clear();
        return "redirect:/";
    }
}
