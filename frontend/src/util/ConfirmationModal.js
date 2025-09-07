import React from 'react';
import { Button, Modal, ModalBody, ModalFooter, ModalHeader } from 'reactstrap';

const ConfirmationModal = ({ message, onConfirm, onCancel, isVisible, toggle }) => {
    return (
        <Modal isOpen={isVisible} toggle={toggle} keyboard={false}>
            <ModalHeader toggle={toggle}>Confirmation</ModalHeader>
            <ModalBody>
                {message}
            </ModalBody>
            <ModalFooter>
                <Button color="primary" onClick={()=>onConfirm()}>Yes</Button>
                <Button color="secondary" onClick={()=>onCancel()}>No</Button>
            </ModalFooter>
        </Modal>
    );
};

export default ConfirmationModal;
