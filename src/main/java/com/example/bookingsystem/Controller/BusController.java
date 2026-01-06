package com.example.bookingsystem.Controller;

import com.example.bookingsystem.Model.Bus.Bus;
import com.example.bookingsystem.Model.Bus.BusTicket;
import com.example.bookingsystem.Model.Order;
import com.example.bookingsystem.Model.Passenger;
import com.example.bookingsystem.Model.User;
import com.example.bookingsystem.Payment.PaymentResponse;
import com.example.bookingsystem.Payment.PaymentService;
import com.example.bookingsystem.Service.Bus.BusService;
import com.example.bookingsystem.Service.Bus.BusTicketService;
import com.example.bookingsystem.Service.OrderService;
import com.example.bookingsystem.config.SecurityUtils;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/bus")
public class BusController {
    public BusController(BusService busService, BusTicketService busTicketService, PaymentService paymentService, OrderService orderService, SecurityUtils securityUtils) {
        this.busService = busService;
        this.busTicketService = busTicketService;
        this.paymentService = paymentService;
        this.orderService = orderService;
        this.securityUtils = securityUtils;
    }


    private final BusService busService;

    private final BusTicketService busTicketService;

    private final PaymentService paymentService;

    private final OrderService orderService;
    
    private final SecurityUtils securityUtils;
    //@Autowired
    //private UserController userController;



    @GetMapping("")
    public ResponseEntity<List<Bus>> listOfBus(){
        List<Bus> busList = busService.returnBuses();
        return ResponseEntity.ok(busList);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Bus> getBusById(@PathVariable Long id){
        Bus bus = busService.getBus(id);
        return ResponseEntity.ok(bus);
    }
    
    @GetMapping("/seat/{id}")
    public ResponseEntity<List<Integer>> busSeats(@PathVariable Long id){
        List<Integer> availableSeats = busService.allTickets(busService.getBus(id));
        return ResponseEntity.ok(availableSeats);
    }

    @GetMapping("/search")
    public ResponseEntity<List<Bus>> returnBus(@RequestParam("from") String from, @RequestParam("to") String to, @RequestParam("date") String date){
        List<Bus> busList = busService.findBySourceAndDestinationAndDate(from, to, date);
        return ResponseEntity.ok(busList);
    }


    @PostMapping("/book")
    public ResponseEntity<String> passengers(@RequestBody List<Passenger> passengers) throws IOException {
        User user = securityUtils.getCurrentUser();
        if (user == null) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.UNAUTHORIZED).body("User not authenticated");
        }
        
        List<Passenger> savedPassenger = busTicketService.saveAll(passengers);
        BusTicket busTicket = new BusTicket();
        busTicket.setUser(user);
        StringBuilder sb = new StringBuilder();
        for(int i=0; i<passengers.size(); i++){
            if (i!=passengers.size()-1){
                sb.append(passengers.get(i).getSeatId());
                sb.append(",");
            }else {
                sb.append(passengers.get(i).getSeatId());
            }
        }
        busTicket.setSeats(sb.toString());

        Bus bus = busService.findBusById(Long.valueOf(passengers.get(0).getBusId()));
        busTicket.setBus(bus);
        int count = passengers.size();
        busTicket.setTotalAmount(bus.getPrice()*count);
        busTicket.setPassengerList(savedPassenger);
        busTicketService.create(busTicket);
        List<Integer> availableSeats=busService.allTickets(busService.getBus(bus.getId()));
        bus.setAvailability(availableSeats.size());

        Order order = orderService.createBusOrder(busTicket, user);

        orderService.save(order);

        PaymentResponse response = null;
        try {
            response = paymentService.createPaymentLink(order);
        }catch (Exception e){
            System.out.println(e.getMessage());
        }

        if(response != null && response.getPayment_url() != null)
            return  ResponseEntity.ok(response.getPayment_url());
        return ResponseEntity.badRequest().body("payment url not generated");
    }
}