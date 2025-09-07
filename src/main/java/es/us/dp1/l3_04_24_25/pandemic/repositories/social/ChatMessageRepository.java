package es.us.dp1.l3_04_24_25.pandemic.repositories.social;

import es.us.dp1.l3_04_24_25.pandemic.model.social.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Integer> {

}
