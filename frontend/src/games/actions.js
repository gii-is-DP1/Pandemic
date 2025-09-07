import CharacterAndActionsInfoModal from "../util/CharacterAndActionsInfoModal";
import NotificationModal from "../util/NotificationModal";
import VaccineModal from "../util/VaccineModal";
import DiscardCardModal from "../util/DiscardCardModal";
import InitiateTradeModal from "../util/InitiateTradeModal";
import SelectPlayerForContaminationModal from "../util/SelectPlayerForContaminationModal";
import SelectPlayerToMoveToAnotherPawnCityModal from "../util/SelectPlayerToMoveToAnotherPawnCityModal";
import SelectCityPawnToMoveOtherCharacterModal from "../util/SelectCityPawnToMoveOtherCharacterModal";
import PossibilityToDiscardCardModal from "../util/PossibilityToDiscardCardModal";
import React from "react";

export default function renderPlayerActionsContainer(matchUpdates) {
    const handleVaccineModal = () => {
        setShowVaccineModal(!showVaccineModal);

    }
    const handleVaccineSelection = async (vaccineColor) => {
        const userPlayer = players.find(player => player.userId === currentUser.id);

        if (!userPlayer) {
            console.error("Jugador actual no encontrado.");
            return;
        }

        const characterId = userPlayer.id;

        if (!characterId) {
            console.error("Faltan datos para realizar la acción.");
            return;
        }

        const url = new URL('/api/v1/action/makeVaccine', window.location.origin);
        url.searchParams.append('characterId', characterId);
        url.searchParams.append('colour', vaccineColor);

        try {
            const response = await fetch(url, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                }
            });

            const data = await response.json();
            console.log('Respuesta del servidor:', data);

            if (!response.ok) {
                if (response.status === 400) {
                    console.error("No se puede realizar la acción: verifica los parámetros enviados.");
                } else if (response.status === 404) {
                    console.error("No se encontró el recurso solicitado.");
                } else {
                    console.error("Error interno del servidor.");
                }
                setNotification({ show: true, message: `Error discovering cure: ${data.message || 'Unknown error'}`, error: true });
                return;
            }

            if (data.success) {
                console.log(data.message);
            } else {
                console.warn(data.message);
            }

        } catch (error) {
            console.error('Error en la petición:', error);
            setNotification({ show: true, message: `Error discovering cure: ${error.message || 'Unknown error'}`, error: true });
        }
        setShowVaccineModal(false);
    }
    const handleDiscardCardModal = () => {
        setShowDiscardCardModal(!showDiscardCardModal);
    }
    const handleDiscardCard = async (card) => {
        const userPlayer = players.find(player => player.userId === currentUser.id);

        if (!userPlayer) {
            console.error("Jugador actual no encontrado.");
            return;
        }

        const characterId = userPlayer.id;

        if (!characterId) {
            console.error("Faltan datos para realizar la acción.");
            return;
        }

        const url = new URL('/api/v1/action/discardCard', window.location.origin);
        url.searchParams.append('characterId', characterId);
        url.searchParams.append('cardId', card.id);

        try {
            const response = await fetch(url, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                }
            });

            const data = await response.json();
            console.log('Respuesta del servidor:', data);
            setShowPossibilityToDiscardCardModal(false);

            if (!response.ok) {
                if (response.status === 400) {
                    console.error("No se puede realizar la acción: verifica los parámetros enviados.");
                } else if (response.status === 404) {
                    console.error("No se encontró el recurso solicitado.");
                } else {
                    console.error("Error interno del servidor.");
                }
                setNotification({ show: true, message: `Error discarding card: ${data.message || 'Unknown error'}`, error: true });
                return;
            }

            if (data.success) {
                console.log(data.message);
                if(turnStage && turnStage!=='PLAYER_ACTIONS') {
                    await handleSelectFunctionStealCard();
                }
            } else {
                console.warn(data.message);
            }

        } catch (error) {
            console.error('Error en la petición:', error);
            setNotification({ show: true, message: `Error discarding card: ${error.message || 'Unknown error'}`, error: true });
        }
        setShowDiscardCardModal(false);
    }

    const handlePlayerSelect = (player) => {
        setSelectedPlayer(player);
    };
    const handleInitiateTradeModal = () => {
        setShowInitiateTradeModal(!showInitiateTradeModal);
    }

//Funcion para moverse entre ciudades vecinas pulsando el botón de movimiento
//Funcion para moverse entre ciudades vecinas pulsando el botón de movimiento
    const handleMoveCityNeighbor = async (cityName) => {
        const userPlayer = players.find(player => player.userId === currentUser.id);
        const characterId = userPlayer ? userPlayer.id : null;

        if (!characterId || !gameId) {
            console.error("Faltan datos para realizar la acción.");
            return;
        }

        const url = new URL('/api/v1/action/movement/neighbor', window.location.origin);
        url.searchParams.append('characterId', characterId);
        url.searchParams.append('cityName', cityName);
        url.searchParams.append('gameId', gameId);

        try {
            const response = await fetch(url, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                }
            });
            console.log('Petición de movimiento:', response);

            if (!response.ok) {
                const errorData = await response.json();
                if (response.status === 400) {
                    console.error("No se puede realizar la acción: no es tu turno, la ciudad no es válida o no estás en la etapa adecuada.");
                } else if (response.status === 404) {
                    console.error("No se encontró el juego, la ciudad o el personaje.");
                } else {
                    console.error("Error interno del servidor.");
                }
                setNotification({ show: true, message: `Error moving to neighbouring city: ${errorData.message || 'Unknown error'}`, error: true });
                return;
            }

            const data = await response.json();
            console.log('Respuesta del servidor:', data);

            if (data !== true) {
                console.warn("No se pudo mover el personaje a la ciudad indicada.");
            }

        } catch (error) {
            console.error('Error en la petición:', error);
            setNotification({ show: true, message: `Error moving to neighbouring city: ${error.message || 'Unknown error'}`, error: true });
        }
    };

//Funcion para moverse entre ciudades volando pulsando cartas
    const handleCardClick = async (card) => {

        // Obtener el jugador actual
        const userPlayer = players.find(player => player.userId === currentUser.id);

        if (!userPlayer) {
            console.error("Jugador actual no encontrado.");
            return;
        }

        // Verificar si el juego está en la fase 'action_stage'
        if (matchUpdates.turnStage === 'PLAYER_ACTIONS') {

            // Obtener los datos necesarios para la petición
            const characterId = userPlayer.id;
            const cityName = userPlayer.cityName;
            const cardId = card.id;

            if (!characterId || !gameId || !cityName || !cardId) {
                console.error("Faltan datos para realizar la acción.");
                return;
            }

            // Construir la URL con query parameters

            const url = new URL('/api/v1/action/movement/cardCity', window.location.origin);
            url.searchParams.append('characterId', characterId);
            url.searchParams.append('cityName', cityName);
            url.searchParams.append('gameId', gameId);
            url.searchParams.append('cardId', cardId);

            try {
                const response = await fetch(url, {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                    }
                });
                console.log('Petición de movimiento:', response);

                if (!response.ok) {
                    const errorData = await response.json();
                    if (response.status === 400) {
                        setNotification({ show: true, message: `Error doing direct flight`, error: true });
                        console.error("No se puede realizar la acción: No es tu turno, no es una carta de ciudad o no estás en la etapa adecuada.");
                    } else if (response.status === 404) {
                        console.error("No se encontró el recurso solicitado.");
                    } else {
                        console.error("Error interno del servidor.");
                    }
                    setNotification({ show: true, message: `Error doing direct flight: ${errorData.message || 'Unknown error'}`, error: true });
                    return;
                }

                const data = await response.json();
                console.log('Respuesta del servidor:', data);

                if (data.success) {
                    if (data.status === 'waiting_for_destination') {
                        console.log('character:', userPlayer);
                        setGameStateMessage(userPlayer.name + ': ' + data.message);
                    }
                    // La acción se realizó con éxito
                    console.log(data.message);
                } else {
                    // La acción no se pudo realizar
                    console.warn(data.message);
                }

            } catch (error) {
                console.error('Error en la petición:', error);
                setNotification({ show: true, message: `Error doing direct flight: ${error.message || 'Unknown error'}`, error: true });
            }

        } else {
            // Si no está en la fase 'action_stage', realizar la acción original
            alert(`Carta seleccionada: ${card.name ? card.name : "Carta de Evento"}`);
        }
    };
//Funcion para elegir destino volando
//Funcion para elegir destino volando
    const handleSelectDestination = async (cityName) => {
        // Obtener el jugador actual
        const userPlayer = players.find(player => player.userId === currentUser.id);

        if (!userPlayer) {
            console.error("Jugador actual no encontrado.");
            return;
        }

        const characterId = userPlayer.id;

        if (!characterId || !gameId || !cityName) {
            console.error("Faltan datos para realizar la acción.");
            return;
        }

        // Construir la URL con query parameters
        const url = new URL('/api/v1/action/movement/selectDestination', window.location.origin);
        url.searchParams.append('characterId', characterId);
        url.searchParams.append('cityName', cityName);
        url.searchParams.append('gameId', gameId);

        try {
            const response = await fetch(url, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                }
            });

            console.log('Petición de selección de destino:', response);

            if (!response.ok) {
                const errorData = await response.json();
                if (response.status === 400) {
                    console.error("No se puede realizar la acción: verifica los parámetros enviados.");
                } else if (response.status === 404) {
                    console.error("No se encontró el recurso solicitado.");
                } else {
                    console.error("Error interno del servidor.");
                }
                setNotification({ show: true, message: `Error doing charter flight: ${errorData.message || 'Unknown error'}`, error: true });
                return;
            }

            const data = await response.json();
            console.log('Respuesta del servidor:', data);

            if (data.success) {
                // La acción se realizó con éxito
                console.log(data.message);
                setGameStateMessage(null);
            } else {
                // La acción no se pudo realizar
                console.warn(data.message);
            }

        } catch (error) {
            console.error('Error en la petición:', error);
            setNotification({ show: true, message: `Error doing charter flight: ${error.message || 'Unknown error'}`, error: true });
        }
    };

    const handleRemoveVirus = async (virusid, cityName) => {
        // Obtener el jugador actual
        const userPlayer = players.find(player => player.userId === currentUser.id);

        if (!userPlayer) {
            console.error("Jugador actual no encontrado.");
            return;
        }

        const characterId = userPlayer.id;

        if (!characterId || !virusid) {
            console.error("Faltan datos para realizar la acción.");
            return;
        }

        // Construir la URL con query parameters
        const url = new URL('/api/v1/action/removeCityVirus', window.location.origin);
        url.searchParams.append('characterId', characterId);
        url.searchParams.append('gameId', gameId);
        url.searchParams.append('virusId', virusid);
        url.searchParams.append('cityName', cityName);

        try {
            const response = await fetch(url, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                }
            });

            console.log('RESPONSE:', response);
            if (!response.ok) {
                const errorData = await response.json();
                if (response.status === 400) {
                    console.error("No se puede realizar la acción: verifica los parámetros enviados.");
                } else if (response.status === 404) {
                    console.error("No se encontró el recurso solicitado.");
                } else {
                    console.error("Error interno del servidor.");
                }
                setNotification({ show: true, message: `Error removing viruses: ${errorData.message || 'Unknown error'}`, error: true });
                return;
            }

            const data = await response.json();
            console.log('Respuesta del servidor:', data);

            if (data.success) {
                // La acción se realizó con éxito
                console.log(data.message);
            } else {
                // La acción no se pudo realizar
                console.warn(data.message);
            }

        } catch (error) {
            console.error('Error en la petición:', error);
            setNotification({ show: true, message: `Error removing viruses: ${error.message || 'Unknown error'}`, error: true });
        }
    };
    const handleStealPlayerDeckCard = async () => {
        // Show the first card to be stolen or the second if the first is epidemic and the second is a crisis card
        const card = PlayableCards.length > 1 && PlayableCards[0].image === "/resources/images/cards/Epidemic.jpg" &&
        PlayableCards[1].image === "/resources/images/cards/Crisis.jpg" ? PlayableCards[1] : PlayableCards[0];
        console.log('Card to steal:', card);
        setCardToShow(card);

        // Wait for 4 seconds
        await new Promise(resolve => setTimeout(resolve, 4000));

        // Hide the card
        setCardToShow(null);
        if ( card.image==="/resources/images/cards/crisisCards/Hot Spot.jpg" || card.image ==="/resources/images/cards/Epidemic.jpg") {
            const InfectionCard = infectionCards[0];
            setInfectionCardToShow(InfectionCard);
            await new Promise(resolve => setTimeout(resolve, 4000));
            setInfectionCardToShow(null);
        }
        if(card.image.startsWith("/resources/images/cards/cityCards/") ||
            card.image.startsWith("/resources/images/cards/eventCards/")){
            if ((actualPlayerTurn && actualPlayerTurn.cards && actualPlayerTurn.cards.length >= 6) ||
                (limitedOptionsCard && limitedOptionsCard.active===true && actualPlayerTurn && actualPlayerTurn.cards
                    && actualPlayerTurn.cards.length >= 5)) {
                setShowPossibilityToDiscardCardModal(!showPossibilityToDiscardCardModal);
                return;
            }
        }
        // Call the API to steal the card
        const userPlayer = players.find(player => player.userId === currentUser.id);
        const characterId = userPlayer ? userPlayer.id : null;

        if (!characterId || !gameId) {
            console.error("Missing data to perform the action.");
            return;
        }
        if (card.image === "/resources/images/cards/crisisCards/Contamination.jpg") {
            setShowSelectPlayerForContaminationModal(!showSelectPlayerForContaminationModal);
        } else {
            const  url = new URL('/api/v1/action/stealPlayerDeckCard', window.location.origin);
            url.searchParams.append('characterId', characterId);
            url.searchParams.append('gameId', gameId);
            await handleStealPlayerDeckCardNotContamination(url);
        }

    };

    const handleStealPlayerDeckCardNotContamination = async (url) => {
        try {
            const response = await fetch(url, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    Authorization: `Bearer ${jwt}`
                }
            });

            const data = await response.json();
            console.log('Server response:', data);

            if (!response.ok) {
                if (response.status === 400) {
                    console.error("Cannot perform the action: check the sent parameters.");
                } else if (response.status === 404) {
                    console.error("Requested resource not found.");
                } else {
                    console.error("Internal server error.");
                }
                setNotification({ show: true, message: `Error stealing card: ${data.message || 'Unknown error'}`, error: true });
                return;
            }

            if (data.success) {
                console.log(data.message);
            } else {
                console.warn(data.message);
            }

        } catch (error) {
            console.error('Request error:', error);
            setNotification({ show: true, message: `Error stealing card: ${error.message || 'Unknown error'}`, error: true });
        }
    };
    const  handlePlayerSelectForContamination = async (player) => {
        await  handleStealCrisisContaminationCard(player);
    }
    const handleStealCrisisContaminationCard = async (player) => {
        if (!player || !player.id) {
            console.error("Selected player for contamination is not valid.");
            return;
        }
        const url = new URL("/api/v1/action/stealPlayerDeckCard", window.location.origin);
        url.searchParams.append('characterId', player.id);
        url.searchParams.append('gameId', gameId);
        try {
            const response = await fetch(url, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    Authorization: `Bearer ${jwt}`
                }
            });

            const data = await response.json();
            console.log('Server response:', data);

            if (!response.ok) {
                if (response.status === 400) {
                    console.error("Cannot perform the action: check the sent parameters.");
                } else if (response.status === 404) {
                    console.error("Requested resource not found.");
                } else {
                    console.error("Internal server error.");
                }
                setNotification({ show: true, message: `Error stealing card: ${data.message || 'Unknown error'}`, error: true });
                return;
            }

            if (data.success) {
                console.log(data.message);
            } else {
                console.warn(data.message);
            }
            setShowSelectPlayerForContaminationModal(!showSelectPlayerForContaminationModal);
        } catch (error) {
            console.error('Request error:', error);
            setNotification({ show: true, message: `Error stealing card: ${error.message || 'Unknown error'}`, error: true });
        }
    };
    const handleSelectFunctionStealCard = async () => {

        if(cards[0].image === "/resources/images/cards/crisisCards/Contamination.jpg"){
            await handleStealCrisisContaminationCard(actualPlayerTurn);
        }
        else{
            const url = new URL('/api/v1/action/stealPlayerDeckCard', window.location.origin);
            url.searchParams.append('characterId', actualPlayerTurn.id);
            url.searchParams.append('gameId', gameId);
            await handleStealPlayerDeckCardNotContamination(url);
        }
    }
    const handleStealInfectionCard = async () => {
        if (infectionCards.length === 0) {
            console.error("No infection cards available to steal.");
            return;
        }

        // Show the first infection card to be stolen
        const card = infectionCards[0];
        setInfectionCardToShow(card);

        // Wait for 4 seconds
        await new Promise(resolve => setTimeout(resolve, 4000));

        // Hide the card
        setInfectionCardToShow(null);
        const userPlayer = players.find(player => player.userId === currentUser.id);
        const characterId = userPlayer ? userPlayer.id : null;
        // Call the API to steal the infection card
        const url = new URL('/api/v1/action/stealInfectionCard', window.location.origin);
        url.searchParams.append('gameId', gameId);
        url.searchParams.append('characterId', characterId);


        try {
            const response = await fetch(url, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                }
            });

            const data = await response.json();
            console.log('Server response:', data);

            if (!response.ok) {
                if (response.status === 400) {
                    console.error("Cannot perform the action: check the sent parameters.");
                } else if (response.status === 404) {
                    console.error("Requested resource not found.");
                } else {
                    console.error("Internal server error.");
                }
                setNotification({ show: true, message: `Error stealing infection card: ${data.message || 'Unknown error'}`, error: true });
                return;
            }

            if (data.success) {
                console.log(data.message);
            } else {
                console.warn(data.message);
            }

        } catch (error) {
            console.error('Request error:', error);
            setNotification({ show: true, message: `Error stealing infection card: ${error.message || 'Unknown error'}`, error: true });
        }
    };
    const handleSelectPawnToMoveModal = () => {
        setShowSelectPlayerToMoveToAnotherPawnCityModal(!showSelectPlayerToMoveToAnotherPawnCityModal);
    }
    const handleSelectPlayer = (player) => {
        if (invokedByNeighbourButton) {
            handleSelectPawnToMoveToNeighbourCity(player);
        } else {
            handleSelectPawnToMoveOtherPawnCity(player);
        }
    };
    const handleSelectPawnToMoveToNeighbourCity = (player) => {
        const playerCityName = player.cityName;
        const playerCity = citiesNP.find(c => c.name === playerCityName);
        const neighboringCities = playerCity? playerCity.connectedCities : [];
        setCitiesToMoveCharacter(neighboringCities);
        setShowSelectPlayerToMoveToAnotherPawnCityModal(!showSelectPlayerToMoveToAnotherPawnCityModal);
        setShowSelectCityPawnToMoveOtherCharacterModal(!showSelectCityPawnToMoveOtherCharacterModal);
    }
    const handleSelectPawnToMoveOtherPawnCity = (player) => {
        const cities = [...new Set(players
            .filter(p => p.id !== player.id && p.cityName !== player.cityName)
            .map(p => p.cityName)
        )];
        setCitiesToMoveCharacter(cities);
        setShowSelectPlayerToMoveToAnotherPawnCityModal(!showSelectPlayerToMoveToAnotherPawnCityModal);
        setShowSelectCityPawnToMoveOtherCharacterModal(!showSelectCityPawnToMoveOtherCharacterModal);
        setSelectedPlayer(player);
    };
    const moveAnotherPawn = async (cityName) => {
        const player = players.find(p => p.id === selectedPlayer.id);
        setSelectedPlayer(null);
        const characterId = player ? player.id : null;

        if (!characterId || !gameId || !cityName || !player) {
            console.error("Missing data to perform the action.");
            return;
        }

        const url = new URL('/api/v1/action/moveCharacterToCity', window.location.origin);
        url.searchParams.append('characterId', characterId);
        url.searchParams.append('cityName', cityName);

        try {
            const response = await fetch(url, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    Authorization: `Bearer ${jwt}`
                }
            });

            console.log('Petición de movimiento:', response);

            if (!response.ok) {
                const errorData = await response.json();
                if (response.status === 400) {
                    console.error("No se puede realizar la acción: verifica los parámetros enviados.");
                } else if (response.status === 404) {
                    console.error("No se encontró el recurso solicitado.");
                } else {
                    console.error("Error interno del servidor.");
                }
                setNotification({ show: true, message: `Error moving another pawn: ${errorData.message || 'Unknown error'}`, error: true });
                return;
            }

            const data = await response.json();
            console.log('Respuesta del servidor:', data);

            if (data.success) {
                // La acción se realizó con éxito
                console.log(data.message);
                setShowSelectCityPawnToMoveOtherCharacterModal(!showSelectCityPawnToMoveOtherCharacterModal);
            } else {
                // La acción no se pudo realizar
                console.warn(data.message);
            }

        } catch (error) {
            console.error('Error en la petición:', error);
            setNotification({ show: true, message: `Error moving another pawn: ${error.message || 'Unknown error'}`, error: true });
        }
    }

    return (
        <div className={"handle-player-actions-super"}>
            {actualPlayerTurn && actualPlayerTurn.userId === currentUser.id && turnStage === "PLAYER_ACTIONS" && (
                <>
                    <button className="vaccine-button-no-modal" onClick={handleVaccineModal}>Make Vaccine</button>
                    <button className="discard-card-button" onClick={handleDiscardCardModal}>Discard Card</button>
                    <button className="initiate-trade-button" onClick={handleInitiateTradeModal}>Give a card
                    </button>
                    {actualPlayerTurn.name === "Dispatcher" && (
                        <>
                            <button
                                className="move-pawn-character-button move-pawn-character-to-neighbouring-city"
                                onClick={() => {
                                    setInvokedByNeighbourButton(true);
                                    setShowSelectPlayerToMoveToAnotherPawnCityModal(true);
                                }}>
                                Move pawn to neighbouring city
                            </button>
                            <button
                                className="move-pawn-character-button move-pawn-character-to-another-pawn-city"
                                onClick={() => {
                                    setInvokedByNeighbourButton(false);
                                    handleSelectPawnToMoveModal()
                                }}>
                                Move pawn to another pawn city
                            </button>
                        </>
                    )}

                </>
            )}

            <CharacterAndActionsInfoModal
                currentUser={currentUser}
                players={players}
                isVisible={showCharacterAndActionsInfoModal}
                toggle={() => setShowCharacterAndActionsInfoModal(!showCharacterAndActionsInfoModal)}
            />

            <VaccineModal
                isVisible={showVaccineModal}
                handleClose={handleVaccineModal}
                handleVaccineSelection={handleVaccineSelection}
            />
            <DiscardCardModal
                isVisible={showDiscardCardModal}
                handleClose={handleDiscardCardModal}
                discardCard={handleDiscardCard}
                cards={actualPlayerTurn ? actualPlayerTurn.cards : []}
            />
            <InitiateTradeModal
                isVisible={showInitiateTradeModal}
                handleClose={handleInitiateTradeModal}
                players={players}
                currentCity={actualPlayerTurn ? actualPlayerTurn.cityName : ''}
                handlePlayerSelect={handlePlayerSelect}
                actualPlayerTurn={actualPlayerTurn}
            />
            <SelectPlayerForContaminationModal
                isVisible={showSelectPlayerForContaminationModal}
                handleClose={() => setShowSelectPlayerForContaminationModal(false)}
                players={players.filter(player => player.userId !== currentUser.id)}
                handleSelectPlayer={handlePlayerSelectForContamination}
            />
            <SelectPlayerToMoveToAnotherPawnCityModal
                isVisible={showSelectPlayerToMoveToAnotherPawnCityModal}
                handleClose={() => setShowSelectPlayerToMoveToAnotherPawnCityModal(false)}
                players={players.filter(player => player.userId !== currentUser.id)}
                handlePlayerSelect={handleSelectPlayer}
            />
            <SelectCityPawnToMoveOtherCharacterModal
                isVisible={showSelectCityPawnToMoveOtherCharacterModal}
                handleClose={() => setShowSelectCityPawnToMoveOtherCharacterModal(false)}
                cities={citiesToMoveCharacter}
                handleSelectCity={moveAnotherPawn}
            />
            <PossibilityToDiscardCardModal
                isVisible={showPossibilityToDiscardCardModal}
                handleClose={async () => {
                    setShowPossibilityToDiscardCardModal(!showPossibilityToDiscardCardModal);
                    await handleSelectFunctionStealCard();
                }}
                handleCardSelect={handleDiscardCard}
                cards={actualPlayerTurn ? actualPlayerTurn.cards : []}
            />
        </div>
    )
}



