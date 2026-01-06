package com.example.bookingsystem.Controller;

import com.example.bookingsystem.Model.*;
import com.example.bookingsystem.Model.Train.Coach;
import com.example.bookingsystem.Model.Train.Train;
import com.example.bookingsystem.Model.Train.TrainTicket;
import com.example.bookingsystem.Payment.PaymentResponse;
import com.example.bookingsystem.Payment.PaymentService;
import com.example.bookingsystem.Repository.Train.TrainRepository;
import com.example.bookingsystem.Service.OrderService;
import com.example.bookingsystem.Service.Train.CoachService;
import com.example.bookingsystem.Service.Train.TrainService;
import com.example.bookingsystem.Service.Train.TrainTicketService;
import com.example.bookingsystem.config.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/train")
public class TrainController {
    public TrainController(TrainService trainService, CoachService coachService, TrainRepository trainRepository, OrderService orderService, PaymentService paymentService, TrainTicketService trainTicketService, SecurityUtils securityUtils) {
        this.trainService = trainService;
        this.coachService = coachService;
        this.trainRepository = trainRepository;
        this.orderService = orderService;
        this.paymentService = paymentService;
        this.trainTicketService = trainTicketService;
        this.securityUtils = securityUtils;
    }


    private final TrainService trainService;


    private final CoachService coachService;

    private final TrainRepository trainRepository;

    private final OrderService orderService;

    private final PaymentService paymentService;

    private final TrainTicketService trainTicketService;
    
    private final SecurityUtils securityUtils;

    @GetMapping("")
    public ResponseEntity<List<Train>> listOfTrain(){
        List<Train> trainList = trainService.returnTrain();
        return ResponseEntity.ok(trainList);
    }

    @GetMapping("/search")
    public ResponseEntity<List<Train>> returnTrain(@RequestParam("from") String from, @RequestParam("to") String to, @RequestParam("date") String date){
        List<Train> trainList = trainService.searchTrain(from, to, date);
        return ResponseEntity.ok(trainList);
    }

    @GetMapping("/{trainId}/coaches")
    public ResponseEntity<List<Coach>> trainTicket(@PathVariable Long trainId){
        List<Coach> coachList = coachService.findByTrainId(trainId);
        return ResponseEntity.ok(coachList);
    }

    @GetMapping("/{trainId}/coach/{coachName}/price")
    public ResponseEntity<Map<String, Object>> getCoachPrice(@PathVariable Long trainId, @PathVariable String coachName) {
        Train train = trainRepository.findById(trainId).orElse(null);
        if (train == null) {
            return ResponseEntity.notFound().build();
        }
        int price = coachService.findPriceByTrainIdAndName(trainId, coachName);
        Map<String, Object> response = new HashMap<>();
        response.put("train", train);
        response.put("price", price);
        response.put("coachName", coachName);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/book/{trainId}/{coachName}/{ticketCount}")
    public ResponseEntity<String> submitTrainPassenger(@PathVariable Long trainId, @PathVariable String coachName, @PathVariable int ticketCount, @RequestBody Map<String, List<Map<String, String>>> requestBody) {
        User user = securityUtils.getCurrentUser();
        if (user == null) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.UNAUTHORIZED).body("User not authenticated");
        }

        List<Map<String, String>> passengers = requestBody.get("passengers");

        TrainTicket trainTicket = new TrainTicket();
        trainTicket.setUser(user);

        trainTicket.setTrain(trainRepository.findById(trainId).orElse(null));
        trainTicket.setCoach(coachService.findCoachByNameAndTrainId(coachName,trainId));
        trainTicket.setTicketCount(ticketCount);
        trainTicketService.save(trainTicket);

        int amount = coachService.findCoachByNameAndTrainId(coachName,trainId).getPrice();
        trainTicket.getCoach().setPrice(amount*ticketCount);

        Order order = orderService.createTrainOrder(trainTicket, user);

        orderService.save(order);

        // Extract seat preferences and process them
        List<String> seatPreferences = passengers.stream()
            .map(p -> p.get("seatPreference"))
                .collect(Collectors.toList());
        coachService.deleteTickets(coachName,trainId,ticketCount,seatPreferences);

        PaymentResponse response = null;
        try {
            response = paymentService.createPaymentLink(order);
        }catch (Exception e){
            System.out.println("Payment link creating error");
        }

        if(response != null && response.getPayment_url() != null)
            return ResponseEntity.ok("{\"paymentUrl\": \"" + response.getPayment_url() + "\"}");
        return ResponseEntity.badRequest().body("payment url not generated");
    }
}
