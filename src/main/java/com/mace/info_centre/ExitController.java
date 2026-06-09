package com.mace.info_centre;

import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ExitController {

    @PostMapping("/log-exit")
    public void logExit(HttpSession session) {
        Long start = (Long) session.getAttribute("startTime");
        if (start != null) {
            long duration = System.currentTimeMillis() - start;
            System.out.println("Gość z IP " + session.getAttribute("user_ip") +
                    " wyszedł. Sesja trwała: " + (duration / 1000) + " sekund.");
            // Tutaj możesz zapisać duration do bazy w tabeli stats, jeśli masz tam kolumnę
        }
    }
}