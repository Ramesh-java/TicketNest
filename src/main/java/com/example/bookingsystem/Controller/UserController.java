package com.example.bookingsystem.Controller;

import com.example.bookingsystem.Model.Bus.BusTicket;
import com.example.bookingsystem.Model.Movie.MovieTicket;
import com.example.bookingsystem.Model.Train.TrainTicket;
import com.example.bookingsystem.Model.User;
import com.example.bookingsystem.Service.Bus.BusTicketService;
import com.example.bookingsystem.Service.Movie.MovieService;
import com.example.bookingsystem.Service.Train.TrainTicketService;
import com.example.bookingsystem.Service.UserService;
import com.example.bookingsystem.config.JwtTokenProvider;
import com.example.bookingsystem.config.SecurityUtils;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class UserController {
    public UserController(UserService userService, BusTicketService busTicketService, MovieService movieService, TrainTicketService trainTicketService, JavaMailSender javaMailSender, JwtTokenProvider jwtTokenProvider, SecurityUtils securityUtils) {
        this.userService = userService;
        this.busTicketService = busTicketService;
        this.movieService = movieService;
        this.trainTicketService = trainTicketService;
        this.javaMailSender = javaMailSender;
        this.jwtTokenProvider = jwtTokenProvider;
        this.securityUtils = securityUtils;
    }


    private final UserService userService;

    private final BusTicketService busTicketService;

    private final MovieService movieService;

    private final TrainTicketService trainTicketService;

    private final JavaMailSender javaMailSender;
    
    private final JwtTokenProvider jwtTokenProvider;
    
    private final SecurityUtils securityUtils;
    //@Getter
    //private User currentuser ;

    @PostMapping("/sign")
    public ResponseEntity<?> sign(@RequestBody Map<String, String> request){
        try {
            String name = request.get("name");
            String email = request.get("email");
            String password = request.get("password");
            
            User user = userService.create(name, email, password);
            String token = jwtTokenProvider.generateToken(user.getId(), user.getEmail());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("user", user);
            response.put("token", token);
            response.put("message", "Registration successful");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/log")
    public ResponseEntity<?> log(@RequestBody Map<String, String> request){
        try {
            String email = request.get("email");
            String password = request.get("password");
            
            User user = userService.findByEmail(email, password);

            if (user != null){
                String token = jwtTokenProvider.generateToken(user.getId(), user.getEmail());
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("user", user);
                response.put("token", token);
                response.put("message", "Login successful");
                return ResponseEntity.ok(response);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", "Invalid email or password");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/dashboard")
    public ResponseEntity<?> dashboard(){
        User user = securityUtils.getCurrentUser();
        if (user == null) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", "User not logged in");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("user", user);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/submit-contact")
    public ResponseEntity<?> requestEmail(@RequestBody Map<String, String> request){
        try {
            String name = request.get("name");
            String email = request.get("email");
            String subject = request.get("subject");
            String message = request.get("message");
            
            SimpleMailMessage simpleMessage = new SimpleMailMessage();
            simpleMessage.setTo("rameshwarrior432@gmail.com");
            simpleMessage.setSubject(subject);
            simpleMessage.setText(name + " has sent you an email \n\n" + message);
            simpleMessage.setReplyTo(email);
            javaMailSender.send(simpleMessage);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Contact form submitted successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/user-ticket")
    public ResponseEntity<?> userTicket(){
        User user = securityUtils.getCurrentUser();
        if (user == null) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", "User not logged in");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        List<BusTicket> busTickets = busTicketService.findByUser(user);
        List<MovieTicket> movieTickets = movieService.findByUser(user);
        List<TrainTicket> trainTickets = trainTicketService.findByUser(user);

        Map<Long, Integer> busSeatCounts = new HashMap<>();
        Map<Long, Integer> movieSeatCounts = new HashMap<>();

        for (BusTicket busTicket : busTickets) {
            busSeatCounts.put(busTicket.getId(), busTicket.getSeatCount());
        }
        for(MovieTicket movieTicket : movieTickets){
            movieSeatCounts.put(movieTicket.getId(), movieTicket.getSeatCount());
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("busTickets", busTickets);
        response.put("trainTickets", trainTickets);
        response.put("movieTickets", movieTickets);
        response.put("busSeatCounts", busSeatCounts);
        response.put("movieSeatCounts", movieSeatCounts);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/logout")
    public ResponseEntity<?> logout(){
        // JWT is stateless, so logout is handled client-side by removing the token
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Logged out successfully");
        return ResponseEntity.ok(response);
    }
}
