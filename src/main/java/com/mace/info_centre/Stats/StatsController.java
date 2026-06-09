package com.mace.info_centre.Stats;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/Stats")
public class StatsController {
    private final StatsRepository statsRepository;

    public StatsController(StatsRepository statsRepository) {
        this.statsRepository = statsRepository;
    }

    @GetMapping("/show")
    public String showStats(Model model){
        model.addAttribute("allStats", statsRepository.findAll());
        return "Stats/dashboard"; // Spring szuka pliku /templates/Stats/dashboard.html
    }
}
