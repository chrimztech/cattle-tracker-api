package zm.ac.unza.cattle.dto.branding;

import jakarta.validation.constraints.NotNull;
import zm.ac.unza.cattle.entity.BrandingRecord;

import java.time.LocalDate;

public record BrandingRequest(
    @NotNull LocalDate brandingDate,
    @NotNull BrandingRecord.Method method,
    String identifierCode,
    String performedBy,
    String notes
) {}
