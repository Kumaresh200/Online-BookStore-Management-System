package com.obms.service;

import com.obms.model.*;
import com.obms.repository.OrderRepository;
import com.obms.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    public PaymentService(PaymentRepository paymentRepository, OrderRepository orderRepository) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional
    public Payment processPayment(Long orderId, String paymentMethod) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setAmount(order.getTotalAmount());
        payment.setPaymentMethod(paymentMethod);
        payment.setPaymentDate(LocalDateTime.now());
        payment.setTransactionId(UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase());
        payment.setStatus(Payment.PaymentStatus.COMPLETED);

        Payment saved = paymentRepository.save(payment);
        order.setStatus(Order.OrderStatus.CONFIRMED);
        orderRepository.save(order);
        return saved;
    }

    public Payment findByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId);
    }
}
