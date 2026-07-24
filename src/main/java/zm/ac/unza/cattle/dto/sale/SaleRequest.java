package zm.ac.unza.cattle.dto.sale;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import zm.ac.unza.cattle.entity.SaleRecord;

import java.time.LocalDate;

public record SaleRequest(
    @NotNull LocalDate saleDate,
    @NotBlank String buyerName,
    String buyerContact,
    @NotNull @Positive Double salePrice,
    SaleRecord.PaymentMethod paymentMethod,
    String notes
) {}
