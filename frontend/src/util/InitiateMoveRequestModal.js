import { Button, Modal, ModalBody, ModalFooter, ModalHeader } from 'reactstrap';

const columnsArray = (array, size) => {
    const columns = [];
    for (let i = 0; i < array.length; i += size) {
        columns.push(array.slice(i, i + size));
    }
    return columns;
};

const InitiateMoveRequestModal = ({ isVisible, handleClose, cities, handleCitySelect }) => {

    const columnCities = columnsArray(cities, 8);

    return (
        <Modal isOpen={isVisible} toggle={handleClose}>
            <ModalHeader toggle={handleClose}>Select Player</ModalHeader>
            <ModalBody>
                <h5>Select a city to move the player:</h5>
                <div style={{ display: 'flex', gap: '40px' }}>
                    {columnCities.map((column, idx) => (
                        <ul key={idx} style={{ listStyleType: 'none', padding: 0 }}>
                            {column.map(cityName => (
                                <li key={cityName} style={{ marginBottom: '5px' }}>
                                    {cityName}
                                    <Button color="primary" style={{ marginLeft: '10px' }} onClick={() => handleCitySelect(cityName)}>
                                        Select</Button>
                                </li>
                            ))}
                        </ul>
                    ))}
                </div>
            </ModalBody>
            <ModalFooter>
                <Button color="secondary" onClick={handleClose}>Cancel</Button>
            </ModalFooter>
        </Modal>
    );
};

export default InitiateMoveRequestModal;

