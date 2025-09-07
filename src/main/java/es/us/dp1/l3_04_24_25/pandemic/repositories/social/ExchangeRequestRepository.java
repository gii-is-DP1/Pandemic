package es.us.dp1.l3_04_24_25.pandemic.repositories.social;

import es.us.dp1.l3_04_24_25.pandemic.model.social.ExchangeRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExchangeRequestRepository extends JpaRepository<ExchangeRequest, Integer> {

    @Query("SELECT er FROM ExchangeRequest er WHERE er.receiver.id = :receiverId AND er.status = 'PENDING' AND er.gameId = :gameId")
    List<ExchangeRequest> findPendingRequestsByReceiverId(@Param("receiverId") Integer receiverId, @Param("gameId") Integer gameId);

    @Query("SELECT er FROM ExchangeRequest er WHERE er.sender.id = :senderId")
    List<ExchangeRequest> findRequestsBySenderId(@Param("senderId") Integer senderId);
}
