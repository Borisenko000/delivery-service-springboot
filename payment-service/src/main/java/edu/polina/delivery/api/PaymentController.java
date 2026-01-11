package edu.polina.delivery.api;

import edu.polina.delivery.domain.PaymentService;
import edu.polina.delivery.http.payment.CreatePaymentRequestDto;
import edu.polina.delivery.http.payment.CreatePaymentResponseDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

     private  final PaymentService service;

    @PostMapping
    public CreatePaymentResponseDto createPayment(
            @RequestBody CreatePaymentRequestDto request
    ) {
        return service.createPayment(request);
    }

}
