import { Button, Modal, ModalBody, ModalFooter, ModalHeader } from 'reactstrap';
const DiscardCardModal = ({isVisible,handleClose, discardCard,cards}) => {
    return (
        <Modal isOpen={isVisible} toggle={handleClose} keyboard={false}>
            <ModalHeader toggle={handleClose}>Discard a Card</ModalHeader>
            <ModalBody>
                <div>
                    <ul>
                        {cards.map(card => (
                            <li key={card.id} style={{marginBottom: '20px'}}>
                                <span className="card-text">
                                    {card.name}
                                </span>
                                <button
                                    className="discard-modal-btn"
                                    style={{ marginLeft: '10px' }}
                                    onClick={() => discardCard(card)}
                                >
                                    Discard
                                </button>
                            </li>
                        ))}
                    </ul>
                </div>
            </ModalBody>
            <ModalFooter>
                <Button color="secondary" onClick={handleClose}>Close</Button>
            </ModalFooter>
        </Modal>
    );
}
export default DiscardCardModal;
