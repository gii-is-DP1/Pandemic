
import { Button, Modal, ModalBody, ModalFooter, ModalHeader } from 'reactstrap';

const CharacterAndActionsInfoModal = ({ currentUser, players = [], isVisible, toggle }) => {
    return (
        <div className="game-match-container">
            <Modal isOpen={isVisible} toggle={toggle} keyboard={false}>
                <ModalHeader toggle={toggle}>Your character and actions</ModalHeader>
                <ModalBody>
                    {players.length > 0 ? (
                        players.map(player => (
                            player.userId === currentUser.id && (
                                <div key={player.id}>
                                    <img src={player.characterImage} alt={player.name} className="character-info"/>
                                    <img src={player.actionsImage} alt={player.name} className="actions-info"/>
                                </div>
                            )
                        ))
                    ) : (
                        <p>No players available</p>
                    )}
                </ModalBody>
                <ModalFooter>
                    <Button color="secondary" onClick={toggle}>Close</Button>
                </ModalFooter>
            </Modal>
        </div>
    );
};

export default CharacterAndActionsInfoModal;
