package Agri.AgriConnect.Repository;

import Agri.AgriConnect.Entity.ServiceEntity;
import Agri.AgriConnect.Entity.tbl_provider_details;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ServiceRepository extends JpaRepository<ServiceEntity, Long> {

    List<ServiceEntity> findByProvider(tbl_provider_details provider);

    Page<ServiceEntity> findByProviderAndDeletedFalse(
            tbl_provider_details provider,
            Pageable pageable);

    Page<ServiceEntity> findByProvider(
            tbl_provider_details provider,
            Pageable pageable);

    Page<ServiceEntity> findByProviderAndDeletedFalseAndServiceNameContainingIgnoreCase(
            tbl_provider_details provider,
            String keyword,
            Pageable pageable);

    Page<ServiceEntity> findByProviderAndServiceNameContainingIgnoreCase(
            tbl_provider_details provider,
            String keyword,
            Pageable pageable);

    List<ServiceEntity> findByStatusTrue();

    Optional<ServiceEntity> findByProviderAndServiceNameIgnoreCaseAndDeletedFalse(
            tbl_provider_details provider,
            String serviceName
    );

    Optional<ServiceEntity> findByProviderAndServiceNameIgnoreCase(
            tbl_provider_details provider,
            String serviceName
    );

    Optional<ServiceEntity> findByIdAndProviderAndDeletedFalse(
            Long id,
            tbl_provider_details provider
    );

    Optional<ServiceEntity> findByIdAndProvider(
            Long id,
            tbl_provider_details provider
    );

    long countByProviderAndDeletedFalse(tbl_provider_details provider);

    long countByProvider(tbl_provider_details provider);

    long countByProviderAndDeletedFalseAndStatusTrueAndAvailabilityTrue(tbl_provider_details provider);

    long countByProviderAndStatusTrueAndAvailabilityTrue(tbl_provider_details provider);

    long countByDeletedFalse();

    long countByDeletedFalseAndStatusTrueAndAvailabilityTrue();

    long countByStatusTrueAndAvailabilityTrue();

    Page<ServiceEntity> findByDeletedFalseAndStatusTrueAndAvailabilityTrue(
            Pageable pageable
    );

    Page<ServiceEntity> findByStatusTrueAndAvailabilityTrue(
            Pageable pageable
    );

    @Query("""
    SELECT s
    FROM ServiceEntity s
    WHERE (s.deleted = false OR s.deleted IS NULL)
    AND s.status = true
    AND s.availability = true
    AND (
        LOWER(s.serviceName) LIKE LOWER(CONCAT('%', :keyword, '%'))
        OR
        LOWER(s.category) LIKE LOWER(CONCAT('%', :keyword, '%'))
    )
    """)
    Page<ServiceEntity> searchServices(
            @Param("keyword") String keyword,
            Pageable pageable
    );

    @Query("""
            SELECT s
            FROM ServiceEntity s
            WHERE (:includeDeleted = true OR s.deleted = false OR s.deleted IS NULL)
            AND (:status IS NULL OR s.status = :status)
            AND (:availability IS NULL OR s.availability = :availability)
            AND (:keyword IS NULL OR :keyword = ''
                 OR LOWER(s.serviceName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                 OR LOWER(s.category) LIKE LOWER(CONCAT('%', :keyword, '%'))
                 OR LOWER(s.district) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
    Page<ServiceEntity> searchAllForAdmin(
            @Param("keyword") String keyword,
            @Param("status") Boolean status,
            @Param("availability") Boolean availability,
            @Param("includeDeleted") boolean includeDeleted,
            Pageable pageable
    );

    void deleteByProvider(tbl_provider_details provider);
}
