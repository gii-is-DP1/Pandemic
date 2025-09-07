import { Button, Modal, ModalBody, ModalFooter, ModalHeader } from 'reactstrap';
const AchievementUnlockedModal = ({ isVisible, toggle, achievement }) => {
    return (
        <div className="game-match-container">
            <Modal isOpen={isVisible} toggle={toggle} keyboard={false}>
                <ModalHeader toggle={toggle}>Achievement Unlocked!</ModalHeader>
                <ModalBody>
                    <h5>{achievement.name}</h5>
                    <img src={achievement.badgeImage} alt={achievement.name} className="achievement-image"/>
                    <p>{achievement.description}</p>
                </ModalBody>
                <ModalFooter>
                    <Button color="secondary" onClick={toggle}>Close</Button>
                </ModalFooter>
            </Modal>
        </div>
    );
}
export default AchievementUnlockedModal;
