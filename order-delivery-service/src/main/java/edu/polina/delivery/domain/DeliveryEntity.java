package edu.polina.delivery.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@Table(name = "deliveries", schema = "delivery")
public class DeliveryEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "order_id", nullable = false, unique = true)
    private Long orderId;

    @Column(name = "courier_name", nullable = false, unique = true)
    private String courierName;

    @Column(name = "eta_minutes", nullable = false)
    private Integer etaMinutes;

}
