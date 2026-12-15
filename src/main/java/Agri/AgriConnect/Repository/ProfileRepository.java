package Agri.AgriConnect.Repository;

import Agri.AgriConnect.Entity.tbl_profiles;
import Agri.AgriConnect.Enum.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProfileRepository extends JpaRepository<tbl_profiles, Long> {

    Optional<tbl_profiles> findByEmail(String email);

    Optional<tbl_profiles> findByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsByUsername(String username);

    @Query("""
            SELECT COUNT(DISTINCT p)
            FROM tbl_profiles p
            LEFT JOIN p.roles r
            WHERE p.role = :role OR r = :role
            """)
    long countUsersByRole(@Param("role") Role role);

    @Query("""
            SELECT DISTINCT p
            FROM tbl_profiles p
            LEFT JOIN p.roles r
            WHERE (p.role = :role OR r = :role)
            AND (:active IS NULL
                 OR (:active = true AND (p.active = true OR p.active IS NULL))
                 OR (:active = false AND p.active = false))
            AND (:keyword IS NULL OR :keyword = ''
                 OR LOWER(p.username) LIKE LOWER(CONCAT('%', :keyword, '%'))
                 OR LOWER(p.email) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
    Page<tbl_profiles> searchUsersByRole(
            @Param("role") Role role,
            @Param("keyword") String keyword,
            @Param("active") Boolean active,
            Pageable pageable
    );
}
