package es.us.dp1.l3_04_24_25.pandemic.repositories.social;

import es.us.dp1.l3_04_24_25.pandemic.model.social.FriendRequest;
import es.us.dp1.l3_04_24_25.pandemic.model.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.Set;

@Repository
public interface FriendRequestRepository extends JpaRepository<FriendRequest, Integer> {

    @Query("SELECT fr FROM FriendRequest fr WHERE fr.receiver= :receiver AND fr.status='PENDING'")
    Set<FriendRequest> findUserRequestsPending(User receiver);
    @Query("SELECT fr FROM FriendRequest fr WHERE fr.sender= :sender")
    Set<FriendRequest> findUserSentRequests(User sender);
    @Query("SELECT fr FROM FriendRequest fr WHERE fr.sender = :sender AND fr.receiver = :receiver AND fr.status = 'PENDING'")
    Optional<FriendRequest> findPendingRequestBetweenUsers(User sender, User receiver);
}
