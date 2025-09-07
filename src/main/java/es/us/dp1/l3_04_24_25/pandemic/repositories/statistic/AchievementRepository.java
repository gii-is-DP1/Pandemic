package es.us.dp1.l3_04_24_25.pandemic.repositories.statistic;

import java.util.Optional;

import es.us.dp1.l3_04_24_25.pandemic.model.statistic.Achievement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AchievementRepository extends JpaRepository<Achievement, Integer> {

    Optional<Achievement> findByName(String name);
}

