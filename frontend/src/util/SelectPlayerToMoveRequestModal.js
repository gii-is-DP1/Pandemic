import { Button, Modal, ModalBody, ModalFooter, ModalHeader } from 'reactstrap';

const SelectPlayerToMoveRequestModal = ({ isVisible, handleClose, players, handlePlayerSelectToMove }) => {
    return (
        <Modal isOpen={isVisible} toggle={handleClose}>
            <ModalHeader toggle={handleClose}>Select Player</ModalHeader>
            <ModalBody>
                <h5>Select a player to move:</h5>
                <ul>
                    {players.map(player => (
                        <li key={player.id} style={{ marginBottom: '5px' }}>
                            {player.name}
                            <Button color="primary" style={{ marginLeft: '10px' }} onClick={() => handlePlayerSelectToMove(player)}>
                                Select</Button>
                        </li>
                    ))}
                </ul>
            </ModalBody>
            <ModalFooter>
                <Button color="secondary" onClick={handleClose}>Cancel</Button>
            </ModalFooter>
        </Modal>
    );
}

export default SelectPlayerToMoveRequestModal;
