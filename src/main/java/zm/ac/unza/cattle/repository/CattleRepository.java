package zm.ac.unza.cattle.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import zm.ac.unza.cattle.entity.Cattle;

import java.time.Instant;
import java.util.List;

public interface CattleRepository extends JpaRepository<Cattle, String> {

    boolean existsByCattleId(String cattleId);

    @Query("""
        SELECT c FROM Cattle c
        LEFT JOIN FETCH c.farm f
        LEFT JOIN FETCH f.owner
        WHERE (:search IS NULL OR :search = ''
               OR LOWER(c.cattleId) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(c.owner)    LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(c.breed)    LIKE LOWER(CONCAT('%', :search, '%')))
        AND (:breed IS NULL OR :breed = '' OR c.breed = :breed)
        AND (:gender IS NULL OR c.gender = :gender)
        AND (:location IS NULL OR :location = '' OR LOWER(c.farmLocation) LIKE LOWER(CONCAT('%', :location, '%')))
        ORDER BY c.registeredAt DESC
        """)
    Page<Cattle> filter(
        @Param("search") String search,
        @Param("breed") String breed,
        @Param("gender") Cattle.Gender gender,
        @Param("location") String location,
        Pageable pageable
    );

    @Query("""
        SELECT c FROM Cattle c
        LEFT JOIN FETCH c.farm f
        LEFT JOIN FETCH f.owner
        WHERE c.farm.id IN :farmIds
        AND (:search IS NULL OR :search = ''
               OR LOWER(c.cattleId) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(c.owner)    LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(c.breed)    LIKE LOWER(CONCAT('%', :search, '%')))
        AND (:breed IS NULL OR :breed = '' OR c.breed = :breed)
        AND (:gender IS NULL OR c.gender = :gender)
        AND (:location IS NULL OR :location = '' OR LOWER(c.farmLocation) LIKE LOWER(CONCAT('%', :location, '%')))
        ORDER BY c.registeredAt DESC
        """)
    Page<Cattle> filterByFarmIds(
        @Param("farmIds") List<String> farmIds,
        @Param("search") String search,
        @Param("breed") String breed,
        @Param("gender") Cattle.Gender gender,
        @Param("location") String location,
        Pageable pageable
    );

    long countByRegisteredAtAfter(Instant since);
    long countByFarmId(String farmId);
    long countByFarmIdIn(List<String> farmIds);
    long countByFarmIdInAndRegisteredAtAfter(List<String> farmIds, Instant since);
    List<Cattle> findByFarmIdOrderByRegisteredAtDesc(String farmId);

    @Query("SELECT c.breed, COUNT(c) FROM Cattle c GROUP BY c.breed ORDER BY COUNT(c) DESC")
    List<Object[]> countByBreed();

    @Query("SELECT c.gender, COUNT(c) FROM Cattle c GROUP BY c.gender")
    List<Object[]> countByGender();

    @Query("SELECT c.breed, COUNT(c) FROM Cattle c WHERE c.farm.id IN :farmIds GROUP BY c.breed ORDER BY COUNT(c) DESC")
    List<Object[]> countByBreedForFarms(@Param("farmIds") List<String> farmIds);

    @Query("SELECT c.gender, COUNT(c) FROM Cattle c WHERE c.farm.id IN :farmIds GROUP BY c.gender")
    List<Object[]> countByGenderForFarms(@Param("farmIds") List<String> farmIds);
}
