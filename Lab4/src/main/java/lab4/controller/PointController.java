package lab4.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import lab4.service.PointService;
import lab4.storage.PointStorage;

@Controller
public class PointController {
    private final PointService pointService;
    private final PointStorage pointStorage;

    public PointController(PointService pointService, PointStorage pointStorage) {
        this.pointService = pointService;
        this.pointStorage = pointStorage;
    }

    @GetMapping("/points")
    public String showPoints(Model model) {
        model.addAttribute("history", pointStorage.getAll());
        return "points";
    }

    @GetMapping("/check")
    public String check(
        @RequestParam("x") double x,
        @RequestParam("y") double y,
        @RequestParam("r") double r,
        RedirectAttributes attributes) {
            try {
                pointService.checkPoint(x, y, r);
            } catch (IllegalArgumentException e) {
                attributes.addFlashAttribute("error", e.getMessage());
            }
            return "redirect:/points";
        }
}
