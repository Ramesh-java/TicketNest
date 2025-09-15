package com.example.bookingsystem.Controller;


import com.example.bookingsystem.Model.Train.Train;
import com.example.bookingsystem.Service.Bus.BusService;
import com.example.bookingsystem.Service.Train.TrainService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/ticket")
public class TicketController {
    public TicketController(BusService busService, TrainService trainService) {
        this.busService = busService;
        this.trainService = trainService;
    }


    private final BusService busService;

    private final TrainService trainService;

    @GetMapping("/seats/{id}")
    public ResponseEntity<List<Integer>> busAvailability(@PathVariable int id){
        List<Integer> availableList = busService.allTickets(busService.getBus(Long.parseLong(String.valueOf(id))));
        return ResponseEntity.ok(availableList);
    }

    @GetMapping("/train/{trainId}")
    public ResponseEntity<Train> getTrainById(@PathVariable long trainId){
        Train train = trainService.getTrain(trainId);
        return ResponseEntity.ok(train);
    }


    @GetMapping("/coachPage")
    public String coach(@RequestParam int tickets,Model model){
        model.addAttribute("count",tickets);
        return "TrainCoach";
    }
}
/*
spring.application.name = BookingSystem
spring.datasource.url = jdbc:mysql://localhost:3306/ticketnest
spring.datasource.username = root
spring.datasource.password = 1357
spring.jpa.show-sql = true
spring.datasource.driver-class-name = com.mysql.cj.jdbc.Driver
spring.jpa.hibernate.ddl-auto = update


spring.mail.host = smtp.gmail.com
spring.mail.port = 587
spring.mail.username =rameshnagappan07@gmail.com
spring.mail.password =${smtp-passkey}
spring.mail.properties.mail.smtp.auth = true
spring.mail.properties.mail.smtp.starttls.enable = true


stripe.api.key =${api-key}
 */

/*
spring:
  application:
    name: BookingSystem
  datasource:
    url: jdbc:mysql://localhost:3306/ticketnest
    username: root
    password: 1357
    driver-class-name: com.mysql.cj.jdbc.Driver

  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true

  mail:
    host: smtp.gmail.com
    port: 587
    username: rameshnagappan07@gmail.com
    password: ${smtp-passkey}
    properties:
      mail:
        smtp:
          auth: true
          starttls:
            enable: true


stripe:
  api:
    key: ${api-key}

 */