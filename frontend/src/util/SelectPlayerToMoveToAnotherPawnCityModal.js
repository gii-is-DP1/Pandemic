// frontend/src/util/SelectPlayerToMoveToAnotherPawnCityModal.js
import { Button, Modal, ModalBody, ModalFooter, ModalHeader } from 'reactstrap';

const SelectPlayerToMoveToAnotherPawnCityModal = ({ isVisible, handleClose, players, handlePlayerSelect }) => {
    return (
        <Modal isOpen={isVisible} toggle={handleClose}>
            <ModalHeader toggle={handleClose}>Select Player</ModalHeader>
            <ModalBody>
                <h5>Select a player to move to another pawn city:</h5>
                <ul>
                    {players.map(player => (
                        <li key={player.id}style={{ marginBottom: '20px' }}>
                            {player.name}
                            <Button color="primary" onClick={() => handlePlayerSelect(player)}
                                    style={{ marginLeft: '10px' }}>Select</Button>
                        </li>
                    ))}
                </ul>
            </ModalBody>
            <ModalFooter>
                <Button color="secondary" onClick={handleClose}>Cancel</Button>
            </ModalFooter>
        </Modal>
    );
};

export default SelectPlayerToMoveToAnotherPawnCityModal;
