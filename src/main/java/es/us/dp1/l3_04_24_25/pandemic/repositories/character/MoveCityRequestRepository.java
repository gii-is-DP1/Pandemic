package es.us.dp1.l3_04_24_25.pandemic.repositories.character;

import es.us.dp1.l3_04_24_25.pandemic.model.character.MoveCityRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MoveCityRequestRepository extends JpaRepository<MoveCityRequest, Integer> {

    @Query("SELECT mr FROM MoveCityRequest mr WHERE mr.receiver.id = :receiverId AND mr.status = 'PENDING' AND mr.gameId = :gameId")
    List<MoveCityRequest> findPendingRequestsByReceiverId(@Param("receiverId") Integer receiverId, @Param("gameId") Integer gameId);

}
