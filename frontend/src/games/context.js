import React, { createContext, useContext, useState } from "react";

const GameContext = createContext();

export const GameProvider = ({ children }) => {
    const [state, setState] = useState({
        players: [],
        cities: [],
        infection: 1,
        outbreak: 0,
        redVaccine: false,
        yellowVaccine: false,
        blueVaccine: false,
        turnStage: null,
        actionsLeft: null,
        gameStateMessage: null,
        notification: { show: false, message: "", error: false },
        showVaccineModal: false,
        showDiscardCardModal: false,
        actualPlayerTurn: null,
    });

    const updateState = (updates) => {
        setState((prevState) => ({ ...prevState, ...updates }));
    };

    return (
        <GameContext.Provider value={{ state, updateState }}>
            {children}
        </GameContext.Provider>
    );
};

export const useGame = () => useContext(GameContext);
