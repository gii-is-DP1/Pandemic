// frontend/src/util/SelectCityPawnToMoveOtherCharacterModal.js
import { Button, Modal, ModalBody, ModalFooter, ModalHeader } from 'reactstrap';

const SelectCityPawnToMoveOtherCharacterModal = ({ isVisible, handleClose, cities, handleSelectCity }) => {
    return (
        <Modal isOpen={isVisible} toggle={handleClose}>
            <ModalHeader toggle={handleClose}>Select City</ModalHeader>
            <ModalBody>
                <h5>Select a city to move the pawn to:</h5>
                <ul>
                    {cities.map((city, index) => (
                        <li key={index} style={{ marginBottom: '20px' }}>
                            {city}
                            <Button color="primary" onClick={() => handleSelectCity(city)}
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

export default SelectCityPawnToMoveOtherCharacterModal;
