package com.example.bookingsystem.Payment;

import com.example.bookingsystem.Model.Order;
import com.stripe.exception.StripeException;

public interface PaymentService {
     PaymentResponse createPaymentLink(Order order) throws StripeException;
}