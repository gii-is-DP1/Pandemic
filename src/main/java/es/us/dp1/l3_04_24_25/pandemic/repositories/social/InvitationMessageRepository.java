package es.us.dp1.l3_04_24_25.pandemic.repositories.social;

import es.us.dp1.l3_04_24_25.pandemic.model.social.InvitationMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvitationMessageRepository extends JpaRepository<InvitationMessage, Integer> {
    @Query("SELECT im FROM InvitationMessage im WHERE im.receiver.id = :receiverId")
    List<InvitationMessage> findInvitationsByReceiverId(@Param("receiverId") Integer receiverId);
}
