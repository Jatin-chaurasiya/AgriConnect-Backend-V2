package Agri.AgriConnect.Repository;

import Agri.AgriConnect.Entity.LgdSubdistrict;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LgdSubdistrictRepository extends JpaRepository<LgdSubdistrict, Integer> {

    List<LgdSubdistrict> findByDistrictCodeOrderBySubdistrictNameEnglishAsc(Integer districtCode);

    List<LgdSubdistrict> findByStateCodeOrderBySubdistrictNameEnglishAsc(Integer stateCode);

    Optional<LgdSubdistrict> findBySubdistrictCode(Integer subdistrictCode);
}
