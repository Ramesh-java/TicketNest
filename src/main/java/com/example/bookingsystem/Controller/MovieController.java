package com.example.bookingsystem.Controller;

import com.example.bookingsystem.Model.Order;
import com.example.bookingsystem.Model.Movie.Movie;
import com.example.bookingsystem.Model.Movie.Seating;
import com.example.bookingsystem.Model.Movie.ShowTime;
import com.example.bookingsystem.Model.Movie.MovieTicket;
import com.example.bookingsystem.Model.User;
import com.example.bookingsystem.Service.OrderService;
import com.example.bookingsystem.Service.Movie.MovieService;
import com.example.bookingsystem.Service.Movie.SeatingService;
import com.example.bookingsystem.Service.Movie.ShowTimeService;
import com.example.bookingsystem.Service.Movie.TicketService;
import com.example.bookingsystem.Payment.PaymentResponse;
import com.example.bookingsystem.Payment.PaymentService;
import com.example.bookingsystem.config.SecurityUtils;
import org.aspectj.weaver.ast.Or;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/api/movie")
@CrossOrigin(origins = "*")
public class MovieController {

    public MovieController(MovieService movieService, ShowTimeService showTimeService, TicketService ticketService, SeatingService seatingService, OrderService orderService,PaymentService paymentService, SecurityUtils securityUtils){
        this.movieService=movieService;
        this.orderService=orderService;
        this.paymentService=paymentService;
        this.seatingService=seatingService;
        this.showTimeService=showTimeService;
        this.ticketService=ticketService;
        this.securityUtils=securityUtils;
    }

    private final MovieService movieService;
    private final ShowTimeService showTimeService;

    private final TicketService ticketService;

    private final SeatingService seatingService;

    private final OrderService orderService;

    private final PaymentService paymentService;
    
    private final SecurityUtils securityUtils;

    @GetMapping("")
    public ResponseEntity<List<Movie>> movieSection(){
        List<Movie> movies = movieService.getAllMovies();
        return ResponseEntity.ok(movies);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Movie> getMovieById(@PathVariable Long id){
        Movie movie = movieService.getMovieById(id);
        return ResponseEntity.ok(movie);
    }
    
    @GetMapping("/{id}/shows")
    public ResponseEntity<Map<String, Object>> shows(@PathVariable Long id){
        Movie movie = movieService.getMovieById(id);
        List<ShowTime> shows = showTimeService.getShowsByMovie(movie);
        Map<String, Object> response = new HashMap<>();
        response.put("movieName", movie.getName());
        response.put("shows", shows);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/seating")
    public ResponseEntity<Map<String, Object>> seatPage(@RequestParam String movieName, @RequestParam String showTime, @RequestParam String showDate, @RequestParam String theatre){
        ShowTime currentShow = showTimeService.getShow(movieName, showDate, showTime);
        Seating seating = seatingService.getSeatingByShow(currentShow);
        List<String> seatRows = Arrays.asList("A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L", "M", "N");
        List<String> bookedSeats = new ArrayList<>();
        List<MovieTicket> bookedTickets = ticketService.getAllTicketsByShowAndSeat(currentShow, seating);
        List<String> availableSeats = new ArrayList<>();

        for(MovieTicket ticket: bookedTickets){
            String[] seatsArr = ticket.getSeats().split(",");
            for (String seat : seatsArr) {
                bookedSeats.add(seat.trim());
            }
        }

        for(String row: seatRows) {
            for (int seatNum = 1; seatNum <= 15; seatNum++) {
                String seatLabel = row + seatNum;
                if (!bookedSeats.contains(seatLabel)) {
                    availableSeats.add(seatLabel);
                }
            }
        }

        Map<String, Object> response = new HashMap<>();
        response.put("availableSeats", availableSeats);
        response.put("movieName", movieName);
        response.put("time", showTime);
        response.put("date", showDate);
        response.put("theatre", theatre);
        response.put("seatRows", seatRows);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/order")
    public ResponseEntity<Map<String, Object>> orderPage(@RequestBody Map<String, String> request){
        String movieName = request.get("movieName");
        String date = request.get("date");
        String time = request.get("time");
        String seats = request.get("seats");
        String row = request.get("row");
        
        User user = securityUtils.getCurrentUser();
        if (user == null) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "User not logged in");
            return ResponseEntity.status(org.springframework.http.HttpStatus.UNAUTHORIZED).body(errorResponse);
        }
        
        MovieTicket currentTicket = new MovieTicket();
        ShowTime currentShow = showTimeService.getShow(movieName, date, time);
        Seating seating = seatingService.getSeatingByShow(currentShow);
        currentTicket.setSeating(seating);
        currentTicket.setShowTime(currentShow);
        int seatCount = (seats.length() == 1) ? 1 : seats.split(",").length;

        double amount = 190 * seatCount;

        seating.setAvailableSeats(seating.getAvailableSeats() - seatCount);
        seatingService.update(seating);

        currentTicket.setAmount(amount);
        currentTicket.setUser(user);
        currentTicket.setSeats(seats);
        currentTicket.setSeatRow(row);
        ticketService.create(currentTicket);
        Order order = orderService.createMovieOrder(currentTicket, user, movieName);

        PaymentResponse paymentResponse = null;
        try {
            paymentResponse = paymentService.createPaymentLink(order);
        } catch (Exception e) {
            System.out.println("error while creating payment link\n" + e.getLocalizedMessage() + "\n" + e.getMessage());
        }

        Map<String, Object> response = new HashMap<>();
        if (paymentResponse != null && paymentResponse.getPayment_url() != null) {
            response.put("success", true);
            response.put("paymentUrl", paymentResponse.getPayment_url());
            return ResponseEntity.ok(response);
        }
        response.put("success", false);
        response.put("error", "Payment link not generated");
        return ResponseEntity.badRequest().body(response);
    }


}
