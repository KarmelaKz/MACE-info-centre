package com.mace.info_centre.Admin;


import com.mace.info_centre.Post.Post;
import com.mace.info_centre.Post.PostRepository;
import com.mace.info_centre.Stats.Stats;
import com.mace.info_centre.Stats.StatsRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AdminRepository adminRepository;
    private final StatsRepository statsRepository;
    private final PostRepository postRepository;

    public AdminController(AdminRepository adminRepository,
                           StatsRepository statsRepository, PostRepository postRepository) {

        this.adminRepository = adminRepository;
        this.statsRepository = statsRepository;
        this.postRepository = postRepository;
    }

    @GetMapping("/login")
    public String showLoginPage(Model model){
        return "admin/login";
    }
    @PostMapping("/login")
    public String handleLogin(@RequestParam String username, @RequestParam String password) {
        if ("admin".equals(username) && "mace123".equals(password)) {
            return "redirect:/admin/dash";
        }
        return "redirect:/admin/login?error";
    }

    @GetMapping("/logout")
    public String handleLogout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate(); // Całkowite czyszczenie sesji i wylogowanie
        }
        return "redirect:/admin/login"; // Powrót do ekranu logowania
    }

    @GetMapping("/dash")
    public String adminDash(Model model){
        Stats adminVisit = new Stats();
        adminVisit.setAdminVisit(true); //admin
        statsRepository.save(adminVisit);

        model.addAttribute("pageTitle", "Panel Admina" );
        model.addAttribute("postsCount", postRepository.count());
        model.addAttribute("posts",postRepository.findAll());

        model.addAttribute("externalVisits", statsRepository.countByIsAdminVisitFalse());
        model.addAttribute("adminVisits", statsRepository.countByIsAdminVisitTrue());
        return "admin/dash";
    }

    @GetMapping("/stats")
    public String adminStats(Model model){
        model.addAttribute("allStats", statsRepository.findAll());
        return "admin/stats";
    }

}
