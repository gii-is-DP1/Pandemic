import React from 'react';

export default function SelectPlayerModal({ isVisible, handleClose, players, handlePlayerSelect }) {
    if (!isVisible) return null;

    return (
        <div className="modal">
            <div className="modal-content">
                <h2>Seleccionar jugador</h2>
                <ul>
                    {players.map(player => (
                        <li key={player.id}>
                            <button onClick={() => handlePlayerSelect(player)}>
                                {player.name}
                            </button>
                        </li>
                    ))}
                </ul>
                <button onClick={handleClose}>Cancelar</button>
            </div>
        </div>
    );
}
