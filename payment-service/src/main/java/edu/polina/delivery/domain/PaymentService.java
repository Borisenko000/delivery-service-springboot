package edu.polina.delivery.domain;

import edu.polina.delivery.http.payment.CreatePaymentRequestDto;
import edu.polina.delivery.http.payment.CreatePaymentResponseDto;

public interface PaymentService {
    public CreatePaymentResponseDto createPayment(CreatePaymentRequestDto request);
}
