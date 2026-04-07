package com.fashionstore.payment;

import com.fashionstore.order.OrderEntity;
import com.fashionstore.order.OrderRepository;
import com.fashionstore.order.OrderStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    public PaymentResponse pay(Long orderId, String userEmail) {
        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        if (!order.getUserEmail().equals(userEmail)) {
            throw new RuntimeException("Unauthorized");
        }
        if (order.getStatus() != OrderStatus.CREATED) {
            throw new RuntimeException("Invalid order state");
        }
        order.setStatus(OrderStatus.PAID);
        Payment payment = new Payment();
        payment.setOrderId(order.getId());
        payment.setStatus("PAID");
        paymentRepository.save(payment);
        return new PaymentResponse(payment.getId(), payment.getStatus());
    }
}