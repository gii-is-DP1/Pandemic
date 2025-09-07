import React from 'react';
import { Button, Modal, ModalBody, ModalFooter, ModalHeader } from 'reactstrap';

const CardSelectionModal = ({ isVisible, handleClose, cards, handleCardSelect, selectedCards, confirmTrade,
                                character, handleCardDeselect }) => {
    const isCharacterResearcher = character.name === 'Researcher';
    const filteredCards = isCharacterResearcher ? cards : cards.filter(card => card.name === character.cityName);

    return (
        <Modal isOpen={isVisible} toggle={handleClose}>
            <ModalHeader toggle={handleClose}>Select Cards to Exchange</ModalHeader>
            <ModalBody>
                <h5>Available Cards:</h5>
                <ul>
                    {filteredCards.map((card) => (
                        <li key={card.id} style={{ marginBottom: '10px' }}>
                            <strong>{card.name}</strong> ({card.colour})
                            <Button
                                color="primary"
                                style={{ marginLeft: '10px' }}
                                onClick={() => handleCardSelect(card)}
                                disabled={selectedCards.includes(card)}
                            >
                                {selectedCards.includes(card) ? 'Selected' : 'Select'}
                            </Button>
                        </li>
                    ))}
                </ul>
                {selectedCards.length > 0 && (
                    <div style={{ marginTop: '20px' }}>
                        <h5>Selected Cards:</h5>
                        <ul>
                            {selectedCards.map((card) => (
                                <li key={card.id}>
                                    {card.name} ({card.colour})
                                    <Button
                                        color="danger"
                                        style={{ marginLeft: '10px' }}
                                        onClick={() => handleCardDeselect(card)}
                                    >
                                        Deselect
                                    </Button>
                                </li>
                            ))}
                        </ul>
                    </div>
                )}
            </ModalBody>
            <ModalFooter>
                <Button color="success" onClick={confirmTrade} disabled={selectedCards.length === 0}>
                    Confirm Trade
                </Button>
                <Button color="secondary" onClick={handleClose}>
                    Cancel
                </Button>
            </ModalFooter>
        </Modal>
    );
};

export default CardSelectionModal;
