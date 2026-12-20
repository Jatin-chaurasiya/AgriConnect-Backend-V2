package Agri.AgriConnect.Repository;

import Agri.AgriConnect.Entity.LgdDistrict;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LgdDistrictRepository extends JpaRepository<LgdDistrict, Integer> {

    List<LgdDistrict> findByStateCodeOrderByDistrictNameEnglishAsc(Integer stateCode);

    Optional<LgdDistrict> findByDistrictCode(Integer districtCode);
}
