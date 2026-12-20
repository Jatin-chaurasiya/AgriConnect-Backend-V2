package Agri.AgriConnect.Repository;

import Agri.AgriConnect.Entity.LgdState;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LgdStateRepository extends JpaRepository<LgdState, Integer> {

    List<LgdState> findAllByOrderByStateNameEnglishAsc();

    Optional<LgdState> findByStateCode(Integer stateCode);

    Optional<LgdState> findFirstByStateNameEnglishIgnoreCase(String stateNameEnglish);
}
