import React from 'react';
import { Button, Modal, ModalBody, ModalFooter, ModalHeader } from 'reactstrap';

const NotificationModal = ({ message, error, isVisible, toggle }) => {
    return (
        <Modal isOpen={isVisible} toggle={toggle} keyboard={false}>
            <ModalHeader toggle={toggle}>{error ? 'Error' : 'Success'}</ModalHeader>
            <ModalBody>
                {message}
            </ModalBody>
            <ModalFooter>
                <Button color="primary" onClick={toggle}>Close</Button>
            </ModalFooter>
        </Modal>
    );
};

export default NotificationModal;
