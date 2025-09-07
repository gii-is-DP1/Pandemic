
import { Button, Modal, ModalBody, ModalFooter, ModalHeader } from 'reactstrap';

const InitiateTradeModal = ({ isVisible, handleClose, players, currentCity, handlePlayerSelect, actualPlayerTurn }) => {


    return (
        <Modal isOpen={isVisible} toggle={handleClose}>
            <ModalHeader toggle={handleClose}>Initiate Trade</ModalHeader>
            <ModalBody>
                <h5>Select a player in your city:</h5>
                <ul>
                    {players.filter(player => player.cityName === currentCity && player.name !== actualPlayerTurn.name).map(player => (
                        <li key={player.id}>
                            {player.name}
                            <Button color="primary" style={{ marginLeft: '10px' }} onClick={() => handlePlayerSelect(player)}>Select</Button>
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

export default InitiateTradeModal;
