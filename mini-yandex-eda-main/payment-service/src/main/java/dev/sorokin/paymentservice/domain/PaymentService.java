package dev.sorokin.paymentservice.domain;

import dev.sorokin.api.http.payment.PaymentMethod;
import dev.sorokin.api.http.payment.PaymentStatus;
import dev.sorokin.api.http.payment.CreatePaymentRequestDto;
import dev.sorokin.api.http.payment.CreatePaymentResponseDto;
import dev.sorokin.paymentservice.domain.db.PaymentEntityMapper;
import dev.sorokin.paymentservice.domain.db.PaymentEntityRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentEntityRepository paymentEntityRepository;
    private final PaymentEntityMapper mapper;

    public CreatePaymentResponseDto makePayment(CreatePaymentRequestDto request) {

        var found = paymentEntityRepository.findByOrderId(request.orderId());

        if (found.isPresent()) {
            log.info("Payment already exists for orderId: {}", request.orderId());
            return mapper.toResponseDto(found.get());
        }

        var entity = mapper.toEntity(request);

        var status = request.paymentMethod().equals(PaymentMethod.QR)
                ? PaymentStatus.PAYMENT_FAILED
                : PaymentStatus.PAYMENT_SUCCEEDED;

        entity.setPaymentStatus(status);

        var saved = paymentEntityRepository.save(entity);
        return mapper.toResponseDto(saved);
    }
}
