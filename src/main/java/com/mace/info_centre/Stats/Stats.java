package com.mace.info_centre.Stats;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;

import java.time.LocalDateTime;

@Entity
@Getter
public class Stats {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime visitTimeStamp;
    private String ipAddress; //żeby wiedzieć skąd są wejścia
    private boolean isAdminVisit;

    public Stats(){} // Pusty konstruktor dla Hibernate
    public Stats(String ipAddress){
        this.visitTimeStamp = LocalDateTime.now();
        this.ipAddress = ipAddress;
    }

    public boolean isAdminVisit(){
        return isAdminVisit;
    }
    public void setAdminVisit(boolean b) {
        this.isAdminVisit = b;
    }
}
