package edu.polina.delivery.api;

import edu.polina.delivery.http.payment.PaymentMethod;

public record OrderPaymentRequestDto(
        PaymentMethod paymentMethod
) {}
