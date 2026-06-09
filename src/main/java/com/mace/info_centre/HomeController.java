package com.mace.info_centre;

import com.mace.info_centre.Stats.Stats;
import com.mace.info_centre.Stats.StatsRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final StatsRepository statsRepository;

    public HomeController(StatsRepository statsRepository) {
        this.statsRepository = statsRepository;
    }

    //Gość: localhost:8081/
    @GetMapping("/welcome")
    public String showGuestPage (Model model, HttpSession session, HttpServletRequest request){

        // Pobieramy IP gościa
        String ipAddress = request.getRemoteAddr();

        if (session.getAttribute("user_ip") == null){
            session.setAttribute("user_ip", ipAddress);
            session.setAttribute("startTime", System.currentTimeMillis());

            if (!ipAddress.equals("127.0.0.1") && !ipAddress.equals("0:0:0:0:0:0:0:1")) {
                Stats newVisit = new Stats();    // 1. Tworzymy nowy wpis o wizycie
                newVisit.setAdminVisit(false); // gość
                statsRepository.save(newVisit);
            }
        }

        /* if (session.getAttribute("user_counted") == null) {
            Stats newVisit = new Stats();    // 1. Tworzymy nowy wpis o wizycie
            newVisit.setAdminVisit(false); // gość
            statsRepository.save(newVisit);  // 2. Zapisujemy go w bazie przez repozytorium
            session.setAttribute("user_counted", true);
        } */

        long Visitscount = statsRepository.count();           // 3. Pobieramy aktualną sumę wszystkich wizyt, żeby pokazać ją na karcie "Stats"
        model.addAttribute("totalVisits", statsRepository.count());
        return "homeGuest";          // To otworzy plik
    }

    @GetMapping("me")
    public String showAdminDash(){
        return "admin/dash";        //localhost:8081/admin/dash
    }

}

