package zm.ac.unza.cattle.dto.cattle;

import zm.ac.unza.cattle.entity.Cattle;
import zm.ac.unza.cattle.entity.Farm;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record CattleResponse(
    String id,
    String cattleId,
    String owner,
    LocalDate dateOfBirth,
    Cattle.Gender gender,
    String color,
    Double weightKg,
    String breed,
    Cattle.HornStatus hornStatus,
    String farmLocation,
    String notes,
    Instant registeredAt,
    String registeredBy,
    String farmId,
    String farmName,
    String farmAddress,
    String farmOwnerUserId,
    String farmOwnerName,
    String farmOwnerPhone,
    String farmOwnerEmail,
    Double farmLatitude,
    Double farmLongitude,
    String aiStatus,
    List<ImageRef> images
) {
    public record ImageRef(String id, String url) {}

    public static CattleResponse from(Cattle c, String baseUrl) {
        List<ImageRef> imgs = c.getImages().stream()
            .map(img -> new ImageRef(img.getId(), baseUrl + "/api/cattle/" + c.getId() + "/images/" + img.getId()))
            .toList();
        Farm farm = c.getFarm();
        return new CattleResponse(
            c.getId(), c.getCattleId(), c.getOwner(), c.getDateOfBirth(),
            c.getGender(), c.getColor(), c.getWeightKg(), c.getBreed(),
            c.getHornStatus(), c.getFarmLocation(), c.getNotes(), c.getRegisteredAt(),
            c.getRegisteredBy() != null ? c.getRegisteredBy().getUsername() : null,
            farm != null ? farm.getId() : null,
            farm != null ? farm.getName() : null,
            farm != null ? farm.getAddress() : null,
            farm != null && farm.getOwner() != null ? farm.getOwner().getId() : null,
            farm != null ? farm.getOwnerName() : null,
            farm != null ? farm.getOwnerPhone() : null,
            farm != null ? farm.getOwnerEmail() : null,
            farm != null ? farm.getLatitude() : null,
            farm != null ? farm.getLongitude() : null,
            c.getAiStatus(),
            imgs
        );
    }
}
