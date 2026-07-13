package zm.ac.unza.cattle.dto.farm;

import jakarta.validation.constraints.NotBlank;

public record FarmRequest(
    @NotBlank String name,
    String ownerName,
    String ownerPhone,
    String ownerEmail,
    String address,
    Double latitude,
    Double longitude,
    Double farmSizeHectares,
    String notes
) {}
