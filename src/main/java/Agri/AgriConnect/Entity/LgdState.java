package Agri.AgriConnect.Entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(name = "lgd_states")
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class LgdState {

    @Id
    @Column(name = "state_code", nullable = false, insertable = false, updatable = false)
    private Integer stateCode;

    @Column(name = "state_name_english", insertable = false, updatable = false)
    private String stateNameEnglish;

    @Column(name = "state_name_local", insertable = false, updatable = false)
    private String stateNameLocal;

    @Column(name = "state_census_2011_code", insertable = false, updatable = false)
    private String stateCensus2011Code;

    @Column(name = "state_or_ut", insertable = false, updatable = false)
    private String stateOrUt;

    @Column(name = "last_updated", insertable = false, updatable = false)
    private String lastUpdated;
}
