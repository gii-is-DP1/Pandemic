import React from "react";
import { Modal, ModalHeader, ModalBody, Button } from "reactstrap";

const SelectPlayerForContaminationModal = ({ isVisible, toggle, players, handleSelectPlayer }) => {
    return (
        <Modal isOpen={isVisible} toggle={toggle} backdrop="static" keyboard={false}>
            <ModalHeader toggle={toggle}>Select player to contaminate his city neighbours</ModalHeader>
            <ModalBody>
                <div>
                    {players.map((player, index) => (
                        <Button
                            color="danger"
                            key={index}
                            onClick={() => handleSelectPlayer(player)}
                            style={{ marginRight: '1rem' }}
                        >
                            {player.name}
                        </Button>
                    ))}
                </div>
            </ModalBody>
        </Modal>
    );
}

export default SelectPlayerForContaminationModal;
