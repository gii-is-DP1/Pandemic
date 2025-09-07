import { Button, Modal, ModalBody, ModalFooter, ModalHeader } from 'reactstrap';
const FriendsListingInvitationLobbyModal = ({ isVisible, toggle, inviteFriend,friends }) => {
    return (
        <div className="friends-container">
            <Modal isOpen={isVisible} toggle={toggle} keyboard={false}>
                <ModalHeader toggle={toggle}>Available Friends</ModalHeader>
                <ModalBody>
                    <div>
                        <ul>
                            {friends.map(friend => (
                                <li key={friend.id}>
                                    <span className="friend-text">
                                        {friend.username}
                                    </span>
                                    <button
                                        className="invite-modal-btn"
                                        onClick={() => inviteFriend(friend)}
                                    >
                                        Invite
                                    </button>
                                </li>
                            ))}
                        </ul>
                    </div>
                </ModalBody>
                <ModalFooter>
                    <Button color="secondary" onClick={toggle}>Close</Button>
                </ModalFooter>
            </Modal>
        </div>
    );
}
export default FriendsListingInvitationLobbyModal;
