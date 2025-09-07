import React from 'react';
import { Modal, Button,ModalBody, ModalFooter, ModalHeader } from 'reactstrap';

const  VaccineModal = ({ isVisible, handleClose, handleVaccineSelection }) => {
    return (
        <Modal isOpen={isVisible} toggle={handleClose} keyboard={false}>
            <ModalHeader toggle={handleClose}>Vaccine Selection</ModalHeader>
            <ModalBody>
                <div className="vaccine-buttons">
                    <Button className="vaccine-button red" onClick={() => handleVaccineSelection('RED')}>RED</Button>
                    <Button className="vaccine-button yellow" onClick={() => handleVaccineSelection('YELLOW')}>YELLOW</Button>
                    <Button className="vaccine-button blue" onClick={() => handleVaccineSelection('BLUE')}>BLUE</Button>
                </div>
            </ModalBody>

            <ModalFooter>
                <Button color="secondary" onClick={handleClose}>Close</Button>
            </ModalFooter>
        </Modal>
    );
}

export default VaccineModal;
