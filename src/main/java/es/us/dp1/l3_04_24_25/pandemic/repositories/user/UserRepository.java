package es.us.dp1.l3_04_24_25.pandemic.repositories.user;

import java.util.List;
import java.util.Optional;

import es.us.dp1.l3_04_24_25.pandemic.model.user.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


public interface UserRepository extends JpaRepository<User, Integer>{

    @Query("SELECT u FROM User u WHERE u.username = :username")
	Optional<User> findByUsername(String username);

	Boolean existsByUsername(String username);

	Optional<User> findById(Integer id);
    Page<User> findAll(Pageable pageable);

	@Query("SELECT u FROM User u WHERE u.authority.authority = :auth")
	Page<User> findAllByAuthority(String auth, Pageable pageable);
	//@Query("DELETE FROM Player o WHERE o.user.id = :userId")
	//@Modifying
	//void deletePlayerRelation(int userId);
    @Query("SELECT u FROM User u WHERE u.username LIKE %:name% AND u.id <> :userId AND u.id NOT IN (SELECT f.id FROM User u JOIN u.friends f WHERE u.id = :userId)")
    List<User> findUsersByName(@Param("name") String name, @Param("userId") Integer userId);
    @Query("SELECT u FROM User u ORDER BY u.statistics.winMatchesAverage DESC")
    List<User> findAllOrderByWinMatchesAverageDesc();

}
