package zm.ac.unza.cattle.dto.sale;

import zm.ac.unza.cattle.entity.SaleRecord;

import java.time.Instant;
import java.time.LocalDate;

public record SaleResponse(
    String id,
    String cattleId,
    LocalDate saleDate,
    String buyerName,
    String buyerContact,
    Double salePrice,
    SaleRecord.PaymentMethod paymentMethod,
    String notes,
    Instant createdAt
) {
    public static SaleResponse from(SaleRecord r) {
        return new SaleResponse(
            r.getId(), r.getCattle().getId(), r.getSaleDate(), r.getBuyerName(),
            r.getBuyerContact(), r.getSalePrice(), r.getPaymentMethod(),
            r.getNotes(), r.getCreatedAt()
        );
    }
}
