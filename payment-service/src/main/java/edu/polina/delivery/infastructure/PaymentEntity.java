package edu.polina.delivery.infastructure;

import edu.polina.delivery.http.payment.PaymentMethod;
import edu.polina.delivery.http.payment.PaymentStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Entity
@Table(schema = "payment", name = "payments")
public class PaymentEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false)
    private PaymentStatus paymentStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false)
    private PaymentMethod paymentMethod;

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Column(name = "amount")
    private BigDecimal amount;


}
