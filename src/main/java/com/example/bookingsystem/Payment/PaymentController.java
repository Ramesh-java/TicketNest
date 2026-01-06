package com.example.bookingsystem.Payment;

import com.example.bookingsystem.Model.Bus.BusTicket;
import com.example.bookingsystem.Model.Movie.MovieTicket;
import com.example.bookingsystem.Model.Order;
import com.example.bookingsystem.Model.Train.TrainTicket;
import com.example.bookingsystem.Service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/payment")
@CrossOrigin(origins = "*")
public class PaymentController {


    private final OrderService orderService;
    public PaymentController(OrderService orderService){
        this.orderService=orderService;
    }

    @GetMapping("/success")
    public ResponseEntity<Map<String, Object>> successPayment(@RequestParam Long order_id){
        Order order = orderService.getOrder(order_id);
        if (order == null) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", "Order not found");
            return ResponseEntity.badRequest().body(errorResponse);
        }
        
        String orderType = order.getBookingType();
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("orderType", orderType);
        
        switch (orderType){
            case "Movie" -> {
                MovieTicket ticketDetails = order.getTicket();
                String nameOfTheMovie = ticketDetails.getShowTime().getMovie().getName();
                String dateOfShow = ticketDetails.getShowTime().getDate();
                String timeOfShow = ticketDetails.getShowTime().getTime();
                String[] bookedSeatList = ticketDetails.getSeats().split(",");
                double paidAmount = ticketDetails.getAmount();
                
                response.put("nameOfTheMovie", nameOfTheMovie);
                response.put("dateOfShow", dateOfShow);
                response.put("timeOfShow", timeOfShow);
                response.put("bookedSeatList", bookedSeatList);
                response.put("paidAmount", paidAmount);
                response.put("paymentStatus", "success");
                response.put("bookedSeats", ticketDetails.getSeats());
                response.put("seats", bookedSeatList.length);
            }
            case "Bus" -> {
                BusTicket busTicket = order.getBusTicket();
                String busName = busTicket.getBus().getName();
                String source = busTicket.getBus().getSource();
                String destination = busTicket.getBus().getDestination();
                String departureTime = busTicket.getBus().getDepartureTime();
                String date = busTicket.getBus().getDate();
                String[] arr = busTicket.getSeats().split(",");
                int seats = arr.length;

                response.put("busName", busName);
                response.put("source", source);
                response.put("destination", destination);
                response.put("departureTime", departureTime);
                response.put("date", date);
                response.put("totalSeats", seats);
                response.put("busSeats", busTicket.getSeats());
            }
            case "Train" -> {
                TrainTicket trainTicket = order.getTrainTicket();
                String trainName = trainTicket.getTrain().getName();
                String source = trainTicket.getTrain().getSource();
                String destination = trainTicket.getTrain().getDestination();
                String departureTime = trainTicket.getTrain().getDepartureTime();
                String date = trainTicket.getTrain().getDate();
                int seats = trainTicket.getTicketCount();
                String coach = trainTicket.getCoach().getName();

                response.put("trainName", trainName);
                response.put("source", source);
                response.put("destination", destination);
                response.put("departureTime", departureTime);
                response.put("date", date);
                response.put("seats", seats);
                response.put("coachName", coach);
            }
        }
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/failed")
    public ResponseEntity<Map<String, Object>> failedPayment(){
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", "Payment failed");
        return ResponseEntity.ok(response);
    }
}



