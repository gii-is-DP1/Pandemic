package es.us.dp1.l3_04_24_25.pandemic.repositories.city;

import es.us.dp1.l3_04_24_25.pandemic.model.city.CityVirus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CityVirusRepository extends JpaRepository<CityVirus, Integer> {

    CityVirus findByCity_IdAndVirus_Id(Integer cityId, Integer virusId);

    @Query("SELECT SUM(cv.quantity) FROM CityVirus cv WHERE cv.city.id = :cityId")
    Integer countByCity_Id(@Param("cityId") Integer cityId);

    List<CityVirus> findByCity_Id(Integer cityId);

    @Query("SELECT cv.quantity FROM CityVirus cv WHERE cv.city.id = :cityId AND cv.virus.id = :virusId")
    Integer findQuantityByCity_IdAndVirus_Id(@Param("cityId") Integer cityId, @Param("virusId") Integer virusId);


}
