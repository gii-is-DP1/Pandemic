package es.us.dp1.l3_04_24_25.pandemic.repositories.user;

import java.util.Optional;

import es.us.dp1.l3_04_24_25.pandemic.model.user.Authorities;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

public interface AuthoritiesRepository extends  CrudRepository<Authorities, Integer>{

	@Query("SELECT DISTINCT auth FROM Authorities auth WHERE auth.authority LIKE :authority%")
	Optional<Authorities> findByName(String authority);

}
