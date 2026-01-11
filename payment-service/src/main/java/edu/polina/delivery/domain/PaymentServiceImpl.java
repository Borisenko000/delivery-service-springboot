package edu.polina.delivery.domain;

import edu.polina.delivery.http.payment.CreatePaymentRequestDto;
import edu.polina.delivery.http.payment.CreatePaymentResponseDto;
import edu.polina.delivery.http.payment.PaymentMethod;
import edu.polina.delivery.http.payment.PaymentStatus;
import edu.polina.delivery.infastructure.PaymentEntityMapper;
import edu.polina.delivery.infastructure.PaymentEntityRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@AllArgsConstructor
@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentEntityRepository repository;
    private final PaymentEntityMapper mapper;

    @Override
    public CreatePaymentResponseDto createPayment(CreatePaymentRequestDto request) {
        log.info("Received request: paymentRequest = {}", request);
        var found = repository.findByOrderId(request.orderId());
        if (found.isPresent()) {
            log.info("Payment already exists for orderId = {}", request.orderId());
            return mapper.toResponseDto(found.get());
        }
        var entity = mapper.toEntity(request);
        var status = request.paymentMethod().equals(PaymentMethod.QR)
                ? PaymentStatus.PAYMENT_FAILED
                : PaymentStatus.PAYMENT_SUCCEEDED;
        entity.setPaymentStatus(status);
        var saved = repository.save(entity);
        return mapper.toResponseDto(entity);
    }
}
