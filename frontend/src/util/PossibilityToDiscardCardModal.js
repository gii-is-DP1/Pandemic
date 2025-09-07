import  {Button, Modal, ModalBody, ModalFooter, ModalHeader}  from 'reactstrap';
const PossibilityToDiscardCardModal = ({isVisible, handleClose, cards, handleCardSelect}) => {
    return (
        <Modal isOpen={isVisible} toggle={handleClose}>
            <ModalHeader toggle={handleClose}>Discard a card</ModalHeader>
            <ModalBody>
                <h5>Select a card to discard if you want to take the stolen one:</h5>
                <ul>
                    {cards.map(card => (
                        <li key={card.id} style={{marginBottom: '20px'}}>
                            {card.name}
                            <Button color="primary" onClick={() => handleCardSelect(card)}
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
}
export default PossibilityToDiscardCardModal;
