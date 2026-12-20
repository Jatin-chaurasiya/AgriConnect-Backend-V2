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
@Table(name = "lgd_subdistricts")
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class LgdSubdistrict {

    @Id
    @Column(name = "subdistrict_code", nullable = false, insertable = false, updatable = false)
    private Integer subdistrictCode;

    @Column(name = "state_code", insertable = false, updatable = false)
    private Integer stateCode;

    @Column(name = "state_name_english", length = 150, insertable = false, updatable = false)
    private String stateNameEnglish;

    @Column(name = "state_name_local", length = 150, insertable = false, updatable = false)
    private String stateNameLocal;

    @Column(name = "state_census_2011_code", length = 20, insertable = false, updatable = false)
    private String stateCensus2011Code;

    @Column(name = "district_code", insertable = false, updatable = false)
    private Integer districtCode;

    @Column(name = "district_name_english", length = 150, insertable = false, updatable = false)
    private String districtNameEnglish;

    @Column(name = "district_name_local", length = 150, insertable = false, updatable = false)
    private String districtNameLocal;

    @Column(name = "district_census_2011_code", length = 20, insertable = false, updatable = false)
    private String districtCensus2011Code;

    @Column(name = "subdistrict_name_english", length = 150, insertable = false, updatable = false)
    private String subdistrictNameEnglish;

    @Column(name = "subdistrict_name_local", length = 150, insertable = false, updatable = false)
    private String subdistrictNameLocal;

    @Column(name = "subdistrict_census_2011_code", length = 20, insertable = false, updatable = false)
    private String subdistrictCensus2011Code;

    @Column(name = "last_updated", length = 30, insertable = false, updatable = false)
    private String lastUpdated;
}
