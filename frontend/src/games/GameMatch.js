import React, {useEffect, useState} from 'react';
import {useNavigate, useParams} from 'react-router-dom';
import useWebSocket from '../hooks/useWebSocket';
import '../static/css/game/match.css';
import '../static/css/game/gameCoordinates.css';
import tokenService from '../services/token.service';
import CharacterAndActionsInfoModal from '../util/CharacterAndActionsInfoModal'
import {faEye, faEyeSlash, faPaperPlane} from "@fortawesome/free-solid-svg-icons";
import { faCircleInfo, faCircleXmark } from '@fortawesome/free-solid-svg-icons';
import {FontAwesomeIcon} from '@fortawesome/react-fontawesome';
import NotificationModal from "../util/NotificationModal";
import VaccineModal from "../util/VaccineModal";
import DiscardCardModal from "../util/DiscardCardModal";
import InitiateTradeModal from "../util/InitiateTradeModal";
import CardSelectionModal from "../util/CardSelectionModal";
import SelectPlayerForContaminationModal from "../util/SelectPlayerForContaminationModal";
import SelectCityPawnToMoveOtherCharacterModal from "../util/SelectCityPawnToMoveOtherCharacterModal";
import SelectPlayerToMoveToAnotherPawnCityModal from "../util/SelectPlayerToMoveToAnotherPawnCityModal";
import PossibilityToDiscardCardModal from "../util/PossibilityToDiscardCardModal";
import ExchangeModal from '../util/ExchangeModal';
import AchievementUnlockedModal from '../util/AchievementUnlockedModal';
import GameTimer from "../util/GameTimer";
import SelectPlayerModal from "../util/SelectPlayerModal";
import SelectPlayerToMoveRequestModal from "../util/SelectPlayerToMoveRequestModal";
import InitiateMoveRequestModal from "../util/InitiateMoveRequestModal";
import MoveRequestModal from "../util/MoveRequestModal";

export default function GameMatch() {
    const currentUser = tokenService.getUser();
    const jwt = tokenService.getLocalAccessToken();
    const {gameId } = useParams();
    const [players, setPlayers] = useState([]);
    const [showCardSelectionModal, setShowCardSelectionModal] = useState(false);
    const [waitingForDestination, setWaitingForDestination] = useState(false);
    const [messages, setMessages] = useState([]);
    const [newMessage, setNewMessage] = useState('');
    const [isChatVisible, setIsChatVisible] = useState(false);
    const [isGameInfoVisible, setIsGameInfoVisible] = useState(false);
    const [newMessageAlert, setNewMessageAlert] = useState(false);
    const [showCharacterAndActionsInfoModal, setShowCharacterAndActionsInfoModal] = useState(false);
    const [animatingCards, setAnimatingCards] = useState(false);
    const [count, setCount] = useState(0);
    const [cards, setCards] = useState([]);
    const [citiesNP, setCities] = useState([]);
    const [outbreak,setOutbreak] = useState(0);
    const [infection, setInfection] = useState(1);
    const [red_vaccine, setRed_vaccine] = useState(false);
    const [yellow_vaccine, setYellow_vaccine] = useState(false);
    const [blue_vaccine, setBlue_vaccine] = useState(false);
    const [gameStateMessage, setGameStateMessage] = useState(null);
    const [notification, setNotification] = useState({ show: false, message: '', error: false });
    const [showVaccineModal, setShowVaccineModal] = useState(false);
    const [showDiscardCardModal, setShowDiscardCardModal] = useState(false);
    const [actualPlayerTurn, setActualPlayerTurn] = useState(null);
    const [turnStage, setTurnStage] = useState(null);
    const [actionsLeft, setActionsLeft] = useState(null);
    const [userPlayer, setUserPlayer] = useState(null);
    const [userCharacter, setUserCharacter] = useState('');
    const [selectedPlayer, setSelectedPlayer] = useState(null);
    const [showInitiateTradeModal, setShowInitiateTradeModal] = useState(false);
    const [infectionCards, setInfectionCards] = useState([]);
    const [infectionCardsDiscarded, setInfectionCardsDiscarded] = useState([]);
    const [playableCards,setPlayableCards] = useState([]);
    const [playableCardsDiscarded,setPlayableCardsDiscarded] = useState([]);
    const [cardToShow, setCardToShow] = useState(null);
    const [infectionCardToShow, setInfectionCardToShow] = useState(null);
    const [showSelectPlayerForContaminationModal, setShowSelectPlayerForContaminationModal] = useState(false);
    const [citiesToMoveCharacter, setCitiesToMoveCharacter] = useState([]);
    const [showSelectCityPawnToMoveOtherCharacterModal, setShowSelectCityPawnToMoveOtherCharacterModal] = useState(false);
    const [showSelectPlayerToMoveToAnotherPawnCityModal, setShowSelectPlayerToMoveToAnotherPawnCityModal] = useState(false);
    const [showPossibilityToDiscardCardModal, setShowPossibilityToDiscardCardModal] = useState(false);
    const [limitedOptionsCard, setLimitedOptionsCard] = useState(null);
    const [invokedByNeighbourButton, setInvokedByNeighbourButton] = useState(false);
    const [playerCardDeckVisible, setPlayerCardDeckVisible] = useState(false);
    const [infectionCardDeckVisible, setInfectionCardDeckVisible] = useState(false);
    const [users, setUsers] = useState([]);
    const [currentPlayerIndex, setCurrentPlayerIndex] = useState(0);
    const [startTime , setStartTime] = useState(new Date());
    const [showAchievementUnlockedModal, setShowAchievementUnlockedModal] = useState(false);
    const [achievement, setAchievement] = useState({});
    const [showPlayerModal, setShowPlayerModal] = useState(false);
    const [showCardModal, setShowCardModal] = useState(false);
    const [showInfectionCard, setShowInfectionCard] = useState(false);

    //INTERCAMBIO DE CARTAS
    const [selectedCards, setSelectedCards] = useState([]);
    const [isExchangeModalVisible, setExchangeModalVisible] = useState(false);
    const [isCardSelectionModalVisible, setCardSelectionModalVisible] = useState(false);
    const [exchangeRequest, setExchangeRequest] = useState(null);
    const [newExchangeAlert, setNewExchangeAlert] = useState(false);
    const [selectedExchange, setSelectedExchange] = useState(null);  // Contendrá la solicitud de intercambio
    const [slPlayer, setSlPlayer] = useState(null);

    //PETICION DE MOVIMIENTO
    const [showSelectPlayerToMoveRequestModal, setShowSelectPlayerToMoveRequestModal] = useState(false);
    const [showInitiateMoveRequestModal, setShowInitiateMoveRequestModal] = useState(false);
    const [isMoveRequestModalVisible, setMoveRequestModalVisible] = useState(false);
    const [slMoveRequestPlayer, setSlMoveRequestPlayer] = useState(null);
    const [moveRequest, setMoveRequest] = useState(null);
    const [selectedMoveRequest, setSelectedMoveRequest] = useState(null);
    const [newMoveRequestAlert, setNewMoveRequestAlert] = useState(false);
    const [selectedCityMoveRequest, setSelectedCityMoveRequest] = useState(null);


    const achievementSound = new Audio("/achievement-unlocked.mp3");
    const navigate = useNavigate();
    const matchUpdates = useWebSocket(`/app/matches/find/${gameId}`, `/topic/match/${gameId}`);
    const exchangeUpdates = useWebSocket(`/app/exchange/subscribe/${gameId}`, `/topic/exchange/${gameId}`);
    const moveRequestUpdates = useWebSocket(`/app/moveRequest/subscribe/${gameId}`, `/topic/moveRequest/${gameId}`);
    const handlePlayerNavigation = (userId, message) => {
        if (currentUser.id === userId) {
            alert(message);
            navigate('/game');
        }
    };

    useEffect(() => {
        if (matchUpdates) {
            console.log(players);
            setStartTime(new Date(matchUpdates.startTime));
            if (matchUpdates && matchUpdates.turnStage !== undefined) {
                setTurnStage(matchUpdates.turnStage);
            }
            if (matchUpdates && matchUpdates.actionsLeft !== undefined) {
                setActionsLeft(matchUpdates.actionsLeft);
            }
            if (matchUpdates && matchUpdates.cards !== undefined) {
                const newInfectionCards = matchUpdates.cards.filter(card => card.type === undefined && card.discarded === false);
                const newInfectionCardsDiscarded = matchUpdates.cards.filter(card => card.type === undefined && card.discarded === true);
                const newPlayableCards = matchUpdates.cards.filter(card => (card.type === "PLAYER" || card.type === "EFFECT") && card.discarded === false);
                const newPlayableCardsDiscarded = matchUpdates.cards.filter(card => (card.type === "PLAYER" || card.type === "EFFECT") && card.discarded === true);
                const newLimitedOptionsCard = matchUpdates.cards.find(card => card.image === "/resources/images/cards/crisisCards/Limited Options.jpg");

                setInfectionCards([...newInfectionCards]);
                setInfectionCardsDiscarded([...newInfectionCardsDiscarded]);
                setPlayableCards([...newPlayableCards]);
                setPlayableCardsDiscarded([...newPlayableCardsDiscarded]);
                setLimitedOptionsCard(newLimitedOptionsCard);

                const newCardToShow = newPlayableCards.length > 1 && newPlayableCards[0].image === "/resources/images/cards/Epidemic.jpg" &&
                newPlayableCards[1].image.startsWith("/resources/images/cards/crisisCards/") ? newPlayableCards[1] : newPlayableCards[0];
                setCardToShow(newCardToShow);

                setInfectionCardToShow(newInfectionCards[0]);
            }
            if(matchUpdates && matchUpdates.playerCardDeckVisible !== undefined) {
                setPlayerCardDeckVisible(matchUpdates.playerCardDeckVisible);
            }
            if(matchUpdates && matchUpdates.infectionCardDeckVisible !== undefined) {
                setInfectionCardDeckVisible(matchUpdates.infectionCardDeckVisible);
            }
            if(matchUpdates && matchUpdates.quietNightActive !== undefined) {
                setShowInfectionCard(matchUpdates.quietNightActive);
            }

            setPlayers(Array.isArray(matchUpdates.characters) ? [...matchUpdates.characters] : []);
            setMessages(prevMessages => {
                if (!isChatVisible && Array.isArray(matchUpdates.messages) && matchUpdates.messages.length > prevMessages.length) {
                    setNewMessageAlert(true);
                }
                return Array.isArray(matchUpdates.messages) ? [...matchUpdates.messages] : prevMessages;
            });

            setCards(Array.isArray(matchUpdates.cards) ? [...matchUpdates.cards] : []);
            setCities(Array.isArray(matchUpdates.cities) ? [...matchUpdates.cities] : []);
            setInfection(matchUpdates.infectionLevel);
            setOutbreak(matchUpdates.outbreakLevel);
            if ( matchUpdates.viruses && matchUpdates.viruses.length > 0) {
                setRed_vaccine(matchUpdates.viruses[0].discoveredCure === true);
                setYellow_vaccine(matchUpdates.viruses[1].discoveredCure === true);
                setBlue_vaccine(matchUpdates.viruses[2].discoveredCure === true);
            }

            // Activar animaciones automáticamente
            if (count === 0 && Array.isArray(matchUpdates.characters)) {
                setAnimatingCards(true);
                const animationDuration = matchUpdates.characters.length * 1000;
                setTimeout(() => setAnimatingCards(false), animationDuration);
                setCount(1);
            }
            // Establecer el jugador actual del turno
            if (Array.isArray(matchUpdates.characters) && matchUpdates.characterIndicator !== undefined) {
                const currentPlayerName = matchUpdates.charactersOrder[matchUpdates.characterIndicator];
                const currentPlayer = matchUpdates.characters.find(player => player.name === currentPlayerName);
                setActualPlayerTurn(currentPlayer);
                const userPlayer = players.find(player => player.userId === currentUser.id);
                setUserPlayer(userPlayer);
                if (userPlayer)
                    setUserCharacter(
                        userPlayer.name
                    )
                console.log(`User's in-game character: ${userCharacter}`)
            }
            if(matchUpdates.status==='FINISHED' && matchUpdates.isVictory===true){
                handlePlayerNavigation(currentUser.id, 'The game has finished, you won');
            }
            else if(matchUpdates.status==='FINISHED' && matchUpdates.isVictory===false){
                handlePlayerNavigation(currentUser.id, 'The game has finished, you lost');
            }
        }
        handleFetchGameUsers();
    }, [matchUpdates]);

    useEffect(() => {
        const fetchGameDetails = async () => {
            try {
                await fetch(`/api/v1/games/${gameId}`);
            } catch (error) {
                console.error("Error parsing JSON response:", error);
            }
        };
        const fetchInitialData = async () => {
            try {
                const response = await fetch(`/api/v1/games/${gameId}`);
                const data = await response.json();
                console.log('Initial data:', data);
                setCities(data.cities);

            } catch (error) {
                console.error('Error fetching initial data:', error);
            }
        };

        fetchGameDetails();
        fetchInitialData();
    }, [gameId]);

    useEffect(() => {
        // Obtener al jugador actual una vez que players se haya actualizado
        const userPlayer = players.find(player => player.userId === currentUser.id);

        if (userPlayer) {
            setWaitingForDestination(userPlayer.awaitingCitySelection);
        } else {
            console.warn("Jugador actual no encontrado en players");
            setWaitingForDestination(false);
            setGameStateMessage(null);
        }
    }, [players, currentUser.id, matchUpdates]);

    useEffect(() => {
        if (!matchUpdates) return;

        matchUpdates.onmessage = (event) => {
            const message = JSON.parse(event.data);
            if (message.type === "exchangeRequest") {
                setSelectedExchange({
                    senderId: message.senderId,
                    cardId: message.cardId,
                });
                setNewExchangeAlert(true);
            }
        };

        return () => {
        };
    }, [matchUpdates]);

    const incrementPlayerIndex = () => {
        setCurrentPlayerIndex((prevIndex) => (prevIndex + 1) % players.length);
    };
    const decrementPlayerIndex = () => {
        setCurrentPlayerIndex((prevIndex) => (prevIndex - 1 + players.length) % players.length);
    };
    const isCurrentUserNotInUsers = !users.some(user => user.id === currentUser.id);

    const handleSendMessage = async () => {
        if (newMessage.trim() === '') return;

        const message = {
            username: currentUser.username,
            message: newMessage,
            timestamp: new Date().toISOString(),
        };

        await fetch(`/api/v1/games/${gameId}/newMessage`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(message),
        });

        setNewMessage('');
    };
    const handleKeyPress = (event) => {
        if (event.key === 'Enter') {
            handleSendMessage();
        }
    };

    const toggleChatVisibility = () => {
        setIsChatVisible(!isChatVisible);
        if(!isChatVisible) {
            setNewMessageAlert(false);
        }
    };

    const toggleGameInfoVisibility = () => {
        setIsGameInfoVisible(!isGameInfoVisible);
    };

    const handleVaccineModal = () => {
        setShowVaccineModal(!showVaccineModal);
    };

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
    };

    const handleDiscardCardModal = () => {
        setShowDiscardCardModal(!showDiscardCardModal);
    };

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
    };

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
        if (card.image.startsWith("/resources/images/cards/cityCards/") && matchUpdates.turnStage === 'PLAYER_ACTIONS') {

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
                    setNotification({
                        show: true,
                        message: `Error doing direct flight: ${errorData.message || 'Unknown error'}`,
                        error: true
                    });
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
                setNotification({
                    show: true,
                    message: `Error doing direct flight: ${error.message || 'Unknown error'}`,
                    error: true
                });
            }
        }
        else if(card.image.startsWith("/resources/images/cards/eventCards/")){
            const characterId = userPlayer.id;
            const cardId = card.id;

            if (!characterId || !gameId || !cardId) {
                console.error("Faltan datos para realizar la acción.");
                return;
            }
            const url = new URL('/api/v1/action/useEventCard', window.location.origin);
            url.searchParams.append('characterId', characterId);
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
                        setNotification({show: true, message: `Error using event card`, error: true});
                        console.error("No se puede realizar la acción de utilizar la carta de evento.");
                    } else if (response.status === 404) {
                        console.error("No se encontró el recurso solicitado.");
                    } else {
                        console.error("Error interno del servidor.");
                    }
                    setNotification({
                        show: true,
                        message: `Error using event card: ${errorData.message || 'Unknown error'}`,
                        error: true
                    });
                    return;
                }

                const data = await response.json();
                console.log('Respuesta del servidor:', data);

                if (data.success) {
                    if (data.status === 'waiting_virus_selection') {
                        console.log('character:', userPlayer);
                        setGameStateMessage(userPlayer.name + ': ' + data.message);
                    }
                    else if(data.status === 'turns_added') {
                        setTimeout(() => {
                            setGameStateMessage(null);
                        }, 5000);
                    }
                    else if (data.status === 'waiting_player_selection') {
                        setShowSelectPlayerToMoveRequestModal(true);
                    }
                    // La acción se realizó con éxito
                    console.log(data.message);
                } else {
                    // La acción no se pudo realizar
                    console.warn(data.message);
                }

            } catch (error) {
                console.error('Error en la petición:', error);
                setNotification({
                    show: true,
                    message: `Error using event card: ${error.message || 'Unknown error'}`,
                    error: true
                });
            }

        }
        else {
            alert(`Carta seleccionada: ${card.name ? card.name : "Carta de Evento"}`);
        }
    };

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

    //Funcion para eliminar virus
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
                if (data.status === 'virus_removed_card') {
                    console.log('character:', userPlayer);
                    setGameStateMessage(userPlayer.name + ': ' + data.message);
                }
                else if(data.status === 'remote_treatment_used'){
                    console.log('character:', userPlayer);
                    setGameStateMessage(userPlayer.name + ': ' + data.message);
                    setTimeout(() => {
                        setGameStateMessage(null);
                    }, 3000);
                }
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

        const card = cardToShow;
        await setPlayerDeckCardVisible();
        // Wait for 4 seconds
        await new Promise(resolve => setTimeout(resolve, 4000));
        await setPlayerDeckCardInvisible();
        if ( card.image==="/resources/images/cards/crisisCards/Hot Spot.jpg" || card.image ==="/resources/images/cards/Epidemic.jpg") {
            await setInfectionDeckCardVisible()
            await new Promise(resolve => setTimeout(resolve, 4000));
            await setInfectionDeckCardInvisible();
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
    };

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

        if(cardToShow.image === "/resources/images/cards/crisisCards/Contamination.jpg"){
            await handleStealCrisisContaminationCard(actualPlayerTurn);
        }
        else{
            const url = new URL('/api/v1/action/stealPlayerDeckCard', window.location.origin);
            url.searchParams.append('characterId', actualPlayerTurn.id);
            url.searchParams.append('gameId', gameId);
            await handleStealPlayerDeckCardNotContamination(url);
        }
    };

    const handleStealInfectionCard = async () => {
        if (infectionCards.length === 0) {
            console.error("No infection cards available to steal.");
            return;
        }
        await setInfectionDeckCardVisible();
        // Wait for 4 seconds
        await new Promise(resolve => setTimeout(resolve, 4000));
        await setInfectionDeckCardInvisible();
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
    };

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
        setSelectedPlayer(player);
    };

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
    };

    const handleLeaveGame = async (id) => {
        const url = new URL(`/api/v1/games/progress/${id}/leave`, window.location.origin);
        try {
            const response = await fetch(url, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    Authorization: `Bearer ${jwt}`
                }
            });

            const contentType = response.headers.get('content-type');
            if (!response.ok) {
                if (contentType && contentType.includes('application/json')) {
                    const data = await response.json();
                    console.error('Error leaving game:', data);
                    setNotification({ show: true, message: `Error leaving game: ${data.message || 'Unknown error'}`, error: true });
                } else {
                    const text = await response.text();
                    console.error('Error leaving game:', text);
                    setNotification({ show: true, message: `Error leaving game: ${text}`, error: true });
                }
                return;
            }

            if (contentType && contentType.includes('application/json')) {
                const data = await response.json();
                console.log('Server response:', data);
            } else {
                const text = await response.text();
                console.log('Server response:', text);
            }
            navigate('/game');
        } catch (error) {
            console.error('Error leaving game:', error);
            setNotification({ show: true, message: `Error leaving game: ${error.message || 'Unknown error'}`, error: true });
        }
    };

    const setPlayerDeckCardVisible = async () => {
        try {
            const response = await fetch(`/api/v1/games/progress/${gameId}/playerDeckCardVisible`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    Authorization: `Bearer ${jwt}`
                }
            });
        }
        catch (error) {
            console.error('Error leaving game:', error);
            setNotification({ show: true, message: `Error setting card visible: ${error.message || 'Unknown error'}`, error: true });
        }
    }
    const setInfectionDeckCardVisible = async () => {
        try {
            const response = await fetch(`/api/v1/games/progress/${gameId}/infectionDeckCardVisible`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    Authorization: `Bearer ${jwt}`
                }
            });
        }
        catch (error) {
            console.error('Error leaving game:', error);
            setNotification({ show: true, message: `Error setting card visible: ${error.message || 'Unknown error'}`, error: true });
        }
    };

    const setPlayerDeckCardInvisible = async () => {
        try {
            const response = await fetch(`/api/v1/games/progress/${gameId}/playerDeckCardInvisible`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    Authorization: `Bearer ${jwt}`
                }
            });
        }
        catch (error) {
            console.error('Error leaving game:', error);
            setNotification({ show: true, message: `Error setting card invisible: ${error.message || 'Unknown error'}`, error: true });
        }
    };

    const setInfectionDeckCardInvisible = async () => {
        try {
            const response = await fetch(`/api/v1/games/progress/${gameId}/infectionDeckCardInvisible`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    Authorization: `Bearer ${jwt}`
                }
            });
        }
        catch (error) {
            console.error('Error leaving game:', error);
            setNotification({ show: true, message: `Error setting card invisible: ${error.message || 'Unknown error'}`, error: true });
        }
    };

    // Indices y vacunas
    const outbreak_div = getOutbreak(outbreak)
    const infection_div = getInfection(infection)
    const vaccines_div = getVaccines(red_vaccine, yellow_vaccine, blue_vaccine)
    console.log(userPlayer ? userPlayer.cards : []);

    //Exchange functions
    const handlePlayerSelectExchange = (player) => {
        setSlPlayer(player);
        toggleInitiateTradeModal();
        toggleCardSelectionModal();
    };

    const toggleInitiateTradeModal = () => {
        setShowInitiateTradeModal(!showInitiateTradeModal);
    };
    const toggleCardSelectionModal = () => {
        setShowCardSelectionModal(!showCardSelectionModal);
    };
    const handleInitiateTradeModal = () => {
        setShowInitiateTradeModal(!showInitiateTradeModal);
    };
    const handleCardSelect=(card)=>{
        if(!selectedCards.includes(card)){
            setSelectedCards([...selectedCards, card]);
        }
    }
    const handlePlayerSelection = (player) => {
        setSelectedPlayer(player);
        console.log("Jugador seleccionado:", player); // Confirmamos el jugador seleccionado
        setShowPlayerModal(false);
        setShowCardModal(true);
    };

    const handleCardSelectionExchange = (card) => {
        if (selectedCards.includes(card)) {
            setSelectedCards(selectedCards.filter(c => c !== card));  // Deseleccionar carta
        } else {
            setSelectedCards([...selectedCards, card]);  // Seleccionar carta
        }
    };
    const handleCardDeselection = (card) => {
        setSelectedCards(selectedCards.filter(c => c !== card));  // Deseleccionar carta
    }

    const confirmTrade = async () => {
        if (!slPlayer || selectedCards.length === 0) {
            alert("Please select a player and at least one card to trade.");
            return;
        }

        try {
            for (const card of selectedCards) {
                const response = await fetch(`/api/v1/exchange-requests?senderId=${actualPlayerTurn.id}&receiverId=${slPlayer.id}&cardId=${card.id}&gameId=${gameId}`, {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json",
                        Authorization: `Bearer ${jwt}`,
                    },
                });

                if (!response.ok) {
                    const errorData = await response.json();
                    console.error("Error creating trade request:", errorData);
                    alert("Failed to send trade request. "+ errorData.message);
                    setSelectedCards([]);
                    return;
                }
            }

            setShowCardSelectionModal(false);
            setSelectedCards([]);

        } catch (error) {
            console.error("Error during trade request:", error);
            alert("An unexpected error occurred.");
            setSelectedCards([]);
        }
    };

    useEffect(() => {
        const fetchPendingRequests = async () => {
            if (!currentUser || !slPlayer) return;

            try {
                console.log("Polling for pending requests...");
                const response = await fetch(`/api/v1/exchange-requests?receiverId=${slPlayer.id}&gameId=${gameId}`, {
                    headers: {
                        Authorization: `Bearer ${jwt}`,
                    },
                });

                if (response.ok) {
                    const receiverPlayer = players.find(player => player.id === exchangeUpdates.receiverId);
                    const data = await response.json();
                    if (data.length > 0 && receiverPlayer && currentUser.id === receiverPlayer.userId) {
                        console.log(data.length, "pending requests found.");
                        console.log("Pending requests (polling):", data[0]);
                        setExchangeRequest(data[0]);
                        setExchangeModalVisible(true);
                    } else {
                        console.log("No pending requests found.");
                        setExchangeModalVisible(false);
                        setExchangeRequest(null);
                    }
                } else {
                    console.error("Failed to fetch pending requests via polling.");
                }
            } catch (error) {
                console.error("Error fetching pending requests via polling:", error);
            }
        };

        const interval = setInterval(fetchPendingRequests, 10000); // Consultar cada 10 segundos como respaldo
        return () => clearInterval(interval);
    }, [slPlayer, jwt]);

     useEffect(() => {
            console.log("Actualizando intercambios:", exchangeUpdates);
            if (exchangeUpdates && exchangeUpdates.senderId === actualPlayerTurn.id) {
                console.log("Nueva solicitud de intercambio recibida:", exchangeUpdates);
                setExchangeRequest(exchangeUpdates);
                setExchangeModalVisible(true);
            }
     }, [exchangeUpdates, currentUser.id]);

    useEffect(() => {
        if(exchangeUpdates && players.length > 0){
            const receiverPlayer = players.find(player => player.id === exchangeUpdates.receiverId);

            if(receiverPlayer){
                const receiverUser=receiverPlayer.userId;
                if(currentUser.id === receiverUser){
                    console.log("Es para ti");
                    console.log("Nueva solicitud de intercambio recibida:", exchangeUpdates);
                    setExchangeRequest(exchangeUpdates)
                    setExchangeModalVisible(true);
                } else {
                    console.log("No es para ti");
                    setExchangeModalVisible(false);
                }
            } else {
                console.log("No se ha encontrado el jugador");
            }
        }

    }, [exchangeUpdates, players, currentUser]);


    useEffect(() => {
        if (!matchUpdates) return;

        matchUpdates.onmessage = (event) => {
            const message = JSON.parse(event.data);
            if (message.type === "exchangeRequest") {
                // Mostrar notificación o modal de intercambio
                setSelectedExchange({
                    senderId: message.senderId,
                    cardId: message.cardId,
                });
                setNewExchangeAlert(true);
            }
        };

        return () => {
        };
    }, [matchUpdates]);

    const handleAcceptTrade = async () => {
        try {
            const response = await fetch(`/api/v1/exchange-requests/${exchangeRequest.id}/accept`, {
                method: "POST",
                headers: {
                    Authorization: `Bearer ${jwt}`,
                },
            });

            if (response.ok) {
                await fetchPendingRequests(); // Verificar solicitudes pendientes
            } else {
                const error = await response.json();
                console.error("Error accepting trade:", error);
                alert("Failed to accept the trade.");
            }
        } catch (error) {
            console.error("Error accepting trade:", error);
            alert("An unexpected error occurred.");
        }
    };

    const handleRejectTrade = async () => {
        try {
            const response = await fetch(`/api/v1/exchange-requests/${exchangeRequest.id}/reject`, {
                method: "POST",
                headers: {
                    Authorization: `Bearer ${jwt}`,
                },
            });

            if (response.ok) {
                await fetchPendingRequests(); // Verificar solicitudes pendientes
            } else {
                const error = await response.json();
                console.error("Error rejecting trade:", error);
                alert("Failed to reject the trade.");
            }
        } catch (error) {
            console.error("Error rejecting trade:", error);
            alert("An unexpected error occurred.");
        }
    };

    const fetchPendingRequests = async () => {
        try {
            const response = await fetch(`/api/v1/exchange-requests?receiverId=${exchangeRequest.receiverId}&gameId=${gameId}`, {
                headers: {
                    Authorization: `Bearer ${jwt}`,
                },
            });

            if (response.ok) {
                const data = await response.json();
                console.log("Fetched exchange requests:", data);

                // Verificar si alguna solicitud tiene estado 'PENDING'
                const pendingRequest = data.find(request => request.status === "PENDING");
                console.log("Pending request:", pendingRequest);
                console.log("Exchange request:", isExchangeModalVisible);
                if (pendingRequest) {
                    console.log("Solicitud pendiente encontrada:", pendingRequest);
                    setExchangeRequest(pendingRequest); // Mostrar la solicitud pendiente
                    setExchangeModalVisible(true);
                } else {
                console.log("No hay solicitudes pendientes.");
                    setExchangeRequest(null); // No hay solicitudes pendientes
                    setExchangeModalVisible(false);
                    console.log("Exchange request:", isExchangeModalVisible);
                }
            } else {
                console.error("Failed to fetch pending requests.");
            }
        } catch (error) {
            console.error("Error fetching pending requests:", error);
        }
    };

    //Funciones para las peticiones de movimiento
    const handlePlayerSelectForMoveRequest = async (player) => {
        setSlMoveRequestPlayer(player);

        const userPlayer = players.find(p => p.userId === currentUser.id);
        if (!userPlayer) {
            console.error("Jugador actual no encontrado.");
            return;
        }

        const selectedCharacterId = player.id;
        const characterId = userPlayer.id;

        if (!characterId || !gameId || !selectedCharacterId) {
            console.error("Faltan datos para realizar la acción.");
            return;
        }

        const url = new URL('/api/v1/action/movement/selectCharacter', window.location.origin);
        url.searchParams.append('gameId', gameId);
        url.searchParams.append('characterId', characterId);
        url.searchParams.append('selectedCharacterId', selectedCharacterId);

        try {
            const response = await fetch(url, {
                method: 'POST',
                headers: {'Content-Type': 'application/json'}
            });

            console.log('Petición de selección de personaje:', response);

            if (!response.ok) {
                const errorData = await response.json();
                if (response.status === 400) {
                    console.error("No se puede realizar la acción: verifica los parámetros enviados.");
                } else if (response.status === 404) {
                    console.error("No se encontró el recurso solicitado.");
                } else {
                    console.error("Error interno del servidor.");
                }
                setNotification({
                    show: true,
                    message: `Error selecting character: ${errorData.message || 'Unknown error'}`,
                    error: true
                });
                return;
            }

            const data = await response.json();
            console.log('Respuesta del servidor:', data);

            if (data.success) {
                // Acción exitosa
                console.log(data.message);
                setShowSelectPlayerToMoveRequestModal(false);
                handleSetCitiesToMovePlayerRequest(player);
                toggleInitiateMoveRequestModal();
            } else {
                // Acción fallida
                console.warn(data.message);
                setSlMoveRequestPlayer(null);
            }

        } catch (error) {
            console.error('Error en la petición:', error);
            setNotification({
                show: true,
                message: `Error selecting character: ${error.message || 'Unknown error'}`,
                error: true
            });
            setSlMoveRequestPlayer(null);
        }
    };


    const toggleInitiateMoveRequestModal = () => {
        setShowInitiateMoveRequestModal(!showInitiateMoveRequestModal);
    };

    const handleSetCitiesToMovePlayerRequest = (player) => {
        const cities = matchUpdates.cities.map(city => ({
            ...city,
            name: city.name
        }));
        console.log("Ciudades:", cities);
        console.log("Jugador:", player.cityName);
        const citiesTM = [...new Set(cities
            .filter(c => c.name !== player.cityName)
            .map(c => c.name)
        )];
        console.log("Ciudades a las que se puede mover:", citiesTM);
        setCitiesToMoveCharacter(citiesTM);
    };

    const handleMoveRequest = async (cityName) => {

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
        const url = new URL('/api/v1/action/movement/airlift', window.location.origin);
        url.searchParams.append('characterId', characterId);
        url.searchParams.append('gameId', gameId);
        url.searchParams.append('cityName', cityName);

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
                    console.error("No se puede realizar la acción: verifica los parámetros enviados.");
                } else if (response.status === 404) {
                    console.error("No se encontró el recurso solicitado.");
                } else {
                    console.error("Error interno del servidor.");
                }
                setNotification({
                    show: true,
                    message: `Error initiating move request: ${errorData.message || 'Unknown error'}`,
                    error: true
                });
                return;
            }

            const data = await response.json();
            console.log('Respuesta del servidor:', data);

            if (data.success) {
                // La acción se realizó con éxito
                console.log(data.message);
                toggleInitiateMoveRequestModal();
            } else {
                // La acción no se pudo realizar
                console.warn(data.message);
            }
            setSlMoveRequestPlayer(null);

        } catch (error) {
            console.error('Error en la petición:', error);
            setNotification({
                show: true,
                message: `Error initiating move request: ${error.message || 'Unknown error'}`,
                error: true
            });
            setSlMoveRequestPlayer(null);
        }
    }

    useEffect(() => {
        const fetchPendingMovementRequests = async () => {
            if (!currentUser || !slMoveRequestPlayer) return;

            try {
                console.log("Polling for pending requests...");
                const response = await fetch(`/api/v1/movementRequests?receiverId=${slMoveRequestPlayer.id}&gameId=${gameId}`, {
                    headers: {
                        Authorization: `Bearer ${jwt}`,
                    },
                });

                if (response.ok) {
                    const receiverPlayer = players.find(player => player.id === moveRequestUpdates.receiverId);
                    const data = await response.json();
                    if (data.length > 0 && receiverPlayer && currentUser.id === receiverPlayer.userId) {
                        console.log(data.length, "pending requests found.");
                        console.log("Pending requests (polling):", data[0]);
                        setMoveRequest(data[0]);
                        setMoveRequestModalVisible(true);
                    } else {
                        console.log("No pending requests found.");
                        setMoveRequestModalVisible(false);
                        setMoveRequest(null);
                    }
                } else {
                    console.error("Failed to fetch pending requests via polling.");
                }
            } catch (error) {
                console.error("Error fetching pending requests via polling:", error);
            }
        };

        const interval = setInterval(fetchPendingMovementRequests, 10000); // Consultar cada 10 segundos como respaldo
        return () => clearInterval(interval);
    }, [slMoveRequestPlayer, jwt]);

    useEffect(() => {
        console.log("Actualizando solicitudes de movimiento:", moveRequestUpdates);
        if (moveRequestUpdates && moveRequestUpdates.senderId === actualPlayerTurn.id) {
            console.log("Nueva solicitud de movimiento recibida:", moveRequestUpdates);
            setMoveRequest(moveRequestUpdates);
            setMoveRequestModalVisible(true);
        }
    }, [moveRequestUpdates, currentUser.id]);

    useEffect(() => {
        if(moveRequestUpdates && players.length > 0){
            const receiverPlayer = players.find(player => player.id === moveRequestUpdates.receiverId);

            if(receiverPlayer){
                const receiverUser=receiverPlayer.userId;
                if(currentUser.id === receiverUser){
                    console.log("Es para ti");
                    console.log("Nueva petición de movimiento recibida:", moveRequestUpdates);
                    setMoveRequest(moveRequestUpdates)
                    setMoveRequestModalVisible(true);
                } else {
                    console.log("No es para ti");
                    setMoveRequestModalVisible(false);
                }
            } else {
                console.log("No se ha encontrado el jugador");
            }
        }

    }, [moveRequestUpdates, players, currentUser]);


    useEffect(() => {
        if (!matchUpdates) return;

        matchUpdates.onmessage = (event) => {
            const message = JSON.parse(event.data);
            if (message.type === "moveRequest") {
                // Mostrar notificación o modal de intercambio
                setSelectedMoveRequest({
                    senderId: message.senderId,
                    cityId: message.cityId,
                });
                setNewMoveRequestAlert(true);
            }
        };

        return () => {
        };
    }, [matchUpdates]);

    const handleAcceptMoveRequest = async () => {
        try {
            const response = await fetch(`/api/v1/movementRequests/${moveRequest.id}/accept`, {
                method: "POST",
                headers: {
                    Authorization: `Bearer ${jwt}`,
                },
            });

            if (response.ok) {
                await fetchPendingMovementRequests(); // Verificar solicitudes pendientes
            } else {
                const error = await response.json();
                console.error("Error accepting move request:", error);
                alert("Failed to accept the move request.");
            }
        } catch (error) {
            console.error("Error accepting move request:", error);
            alert("An unexpected error occurred.");
        }
    };

    const handleRejectMoveRequest = async () => {
        try {
            const response = await fetch(`/api/v1/movementRequests/${moveRequest.id}/reject`, {
                method: "POST",
                headers: {
                    Authorization: `Bearer ${jwt}`,
                },
            });

            if (response.ok) {
                await fetchPendingMovementRequests(); // Verificar solicitudes pendientes
            } else {
                const error = await response.json();
                console.error("Error rejecting move request:", error);
                alert("Failed to reject the move request.");
            }
        } catch (error) {
            console.error("Error rejecting move request:", error);
            alert("An unexpected error occurred.");
        }
    };

    const fetchPendingMovementRequests = async () => {
        try {
            const response = await fetch(`/api/v1/movementRequests?receiverId=${moveRequest.receiverId}&gameId=${gameId}`, {
                headers: {
                    Authorization: `Bearer ${jwt}`,
                },
            });

            if (response.ok) {
                const data = await response.json();
                console.log("Fetched movement requests:", data);

                // Verificar si alguna solicitud tiene estado 'PENDING'
                const pendingRequest = data.find(request => request.status === "PENDING");
                console.log("Pending request:", pendingRequest);
                console.log("Movement request:", isMoveRequestModalVisible);
                if (pendingRequest) {
                    console.log("Solicitud pendiente encontrada:", pendingRequest);
                    setMoveRequest(pendingRequest); // Mostrar la solicitud pendiente
                    setMoveRequestModalVisible(true);
                } else {
                    console.log("No hay solicitudes pendientes.");
                    setMoveRequest(null); // No hay solicitudes pendientes
                    setMoveRequestModalVisible(false);
                    console.log("Movement request:", isMoveRequestModalVisible);
                }
            } else {
                console.error("Failed to fetch movement requests.");
            }
        } catch (error) {
            console.error("Error fetching movement requests:", error);
        }
    };

    const handleFetchGameUsers = async () => {
        try {
            const response = await fetch(`/api/v1/games/${gameId}/users`, {
                headers: {
                    'Content-Type': 'application/json',
                    Authorization: `Bearer ${jwt}`
                }
            });

            if (!response.ok) {
                console.error('Failed to fetch game users');
                return;
            }

            const data = await response.json();
            setUsers([...data]);
            console.log('Game users:', data);

            if (data && data.length > 0) {
                for (const user of data) {
                    if (user.id === currentUser.id && user.hasSeenNewAchievement === false) {
                        setAchievement(user.achievements[user.achievements.length - 1]);
                        setShowAchievementUnlockedModal(true);
                        achievementSound.play();
                    }
                }
            }
        } catch (error) {
            console.error('Error fetching game users:', error);
        }
    };

    const handleSetAchievementSeen = async (userId) => {
        try {
            const response = await fetch(`/api/v1/users/${userId}/achievements/seen`, {
                method: 'PUT',
                headers: {
                    'Content-Type': 'application/json',
                    Authorization: `Bearer ${jwt}`
                }
            });

            if (!response.ok) {
                console.error('Failed to set achievement as seen');
            }
        } catch (error) {
            console.error('Error setting achievement as seen:', error);
        }
    };

    //Lista de ciudades y su color para la carga en el html
    const cityColors = {
        seattle: 'red',
        calgary: 'red',
        minneapolis: 'red',
        sanfrancisco: 'red',
        denver: 'red',
        losangeles: 'red',
        phoenix: 'red',
        dallas: 'red',
        indianapolis: 'blue',
        toronto: 'blue',
        montreal: 'blue',
        boston: 'blue',
        newyork: 'blue',
        washington: 'blue',
        atlanta: 'blue',
        chicago: 'blue',
        monterrey: 'yellow',
        guadalajara: 'yellow',
        mexicocity: 'yellow',
        havana: 'yellow',
        miami: 'yellow',
        tegucigalpa: 'yellow',
        santodomingo: 'yellow',
        neworleans: 'yellow',
    };

    const assignCityColor = cityName => cityColors[cityName.toLowerCase()] || 'gray';

    //Lista de ciudades con el nombre parseado y el color asignado
    const cities = citiesNP.map(city => ({
        ...city,
        nombreOriginal: city.name,
        name: city.name
            .trim()
            .replace(/\s+/g, '') // Eliminar espacios
            .toLowerCase(),// Convertir a minúsculas
        color: assignCityColor(city.name.trim()
            .replace(/\s+/g, '') // Eliminar espacios
            .toLowerCase())
    }));

    //Constantes colores peones
    const pawnColors = {
        'medic': 'PeonNaranja.png',
        'dispatcher': 'PeonRosa.png',
        'researcher': 'PeonMarron.png',
        'generalist': 'PeonGris.png'
    };

    const pawnTypes = {
        'medic': 'orange',
        'dispatcher': 'pink',
        'researcher': 'brown',
        'generalist': 'grey' // Peón Gris
    };

    return (
        <div className="game-match-container">
            {gameStateMessage && (
                <div className="message-trapezoid">
                    {gameStateMessage}
                </div>
            )}
            <GameTimer startTime={startTime} />
            <div className="board-container">
                <img src={'/Tablero.png'} alt="Game Board" className="game-board"/>

                <button className={`toggle-game-info-button ${isGameInfoVisible ? 'game-info-visible' : ''}`}
                        onClick={toggleGameInfoVisibility}>
                    <FontAwesomeIcon icon={isGameInfoVisible ? faCircleXmark : faCircleInfo}/>
                </button>

                <div className={`game-info ${isGameInfoVisible ? '' : 'hidden'}`}>
                    <h2>Turn Information</h2>
                    <div className="game-info-row">
                        <span className="game-info-title">Current Player:</span>
                        <span className="game-info-value">
                            {actualPlayerTurn ? actualPlayerTurn.name : 'Unknown'}
                        </span>
                        <span className="game-info-title">Actions Left:</span>
                        <span className="game-info-value">
                            {actionsLeft}
                        </span>
                        <span className="game-info-title">Turn Stage:</span>
                        <span className="game-info-value">
                            {turnStage}
                        </span>
                    </div>
                </div>

                <button className="Leave-Game-Button" onClick={() => handleLeaveGame(gameId)}>Leave Game</button>
                <button className="discard-card-button" onClick={handleDiscardCardModal}>Discard Card</button>
                {actualPlayerTurn && actualPlayerTurn.userId === currentUser.id && turnStage === "PLAYER_ACTIONS" && (
                    <>
                        <button className="vaccine-button-no-modal" onClick={handleVaccineModal}>Make Vaccine</button>
                        <button className="initiate-trade-button" onClick={handleInitiateTradeModal}>Exchange card
                        </button>
                        {actualPlayerTurn.name === "Dispatcher" && (
                            <>
                                <button
                                    className="move-pawn-character-button move-pawn-character-to-neighbouring-city"
                                    onClick={() => {
                                        setInvokedByNeighbourButton(true);
                                        setShowSelectPlayerToMoveToAnotherPawnCityModal(true);
                                    }}>
                                    Move pawn to a neighbouring city
                                </button>
                                <button
                                    className="move-pawn-character-button move-pawn-character-to-another-pawn-city"
                                    onClick={() => {
                                        setInvokedByNeighbourButton(false);
                                        handleSelectPawnToMoveModal()
                                    }}>
                                    Move pawn to another pawn's city
                                </button>
                            </>
                        )}
                    </>
                )}

                <div className="infection-cards-wrapper">
                    <div className="infection-cards">
                        {infectionCardsDiscarded.length > 0 && (
                            <div className="discarded-infection-card">
                                <img src="/resources/images/cards/Back_infection.png" alt="Discarded Infection Card"/>
                            </div>)}
                        {infectionCards.length > 0 && (
                            <div className="infection-deck-container">
                                <img src="/resources/images/cards/Infection_deck.png"/>
                                {turnStage === "INFECTION_DECK" && actualPlayerTurn && actualPlayerTurn.userId === currentUser.id && infectionCardDeckVisible === false && (
                                    <div className="infection-cards-deck">
                                        <div className="message-trapezoid">
                                            Steal cards from the infection deck
                                        </div>
                                        <button className="infection-cards-button"
                                                onClick={handleStealInfectionCard}></button>
                                    </div>
                                )}
                            </div>
                        )}
                    </div>
                </div>

                <div className="playable-cards-wrapper">
                    <div className="playable-cards">
                        {playableCardsDiscarded.length > 0 && (
                            <div className="discarded-player-card">
                                <img src="/resources/images/cards/Back_player.png" alt="Discarded Player Card"/>
                            </div>)}
                        {playableCards.length > 0 && (
                            <div className={"playable-deck-container"}>
                                <img src="/resources/images/cards/Player_deck.png"/>
                                {turnStage === "PLAYER_DECK" && actualPlayerTurn && actualPlayerTurn.userId === currentUser.id && playerCardDeckVisible === false && (
                                    <div className="playable-cards-deck">
                                        <div className="message-trapezoid">
                                            Steal cards from the players deck
                                        </div>
                                        <button className="playable-cards-button"
                                                onClick={handleStealPlayerDeckCard}></button>
                                    </div>
                                )}
                            </div>
                        )}
                    </div>
                </div>

                {cardToShow && playerCardDeckVisible && playerCardDeckVisible === true && (
                    <div className="card-to-show">
                        <img src={cardToShow.image} alt={cardToShow.name} className="card-image"/>
                    </div>
                )}

                {infectionCardToShow && infectionCardDeckVisible && infectionCardDeckVisible === true && showInfectionCard === false &&(
                    <div className="card-to-show">
                        <img src={infectionCardToShow.image} alt={infectionCardToShow.name} className="card-image"/>
                    </div>
                )}

                <div id="cities">
                    {cities.map(city => (
                        <div key={city.id} id={city.name} className="city">
                            <button
                                id={`${city.name}-btn`}
                                className={`cityButton ${city.color}`}
                                onClick={() => {
                                    if (waitingForDestination) {
                                        handleSelectDestination(city.nombreOriginal);
                                    } else {
                                        handleMoveCityNeighbor(city.nombreOriginal);
                                    }
                                }} // Llamada a la función moverse a vecino cuando se pulse el botón
                            ></button>

                            {/* Renderizamos los virus directamente */}
                            <div id={`${city.name.toLowerCase()}-viruses`} className="city-viruses">
                                {city.cityViruses.map(virus => (
                                    [...Array(virus.quantity)].map((_, i) => {
                                        let virusId;
                                        switch (virus.colour) {
                                            case 'RED':
                                                virusId = 'virus-red';
                                                break;
                                            case 'BLUE':
                                                virusId = 'virus-blue';
                                                break;
                                            case 'YELLOW':
                                                virusId = 'virus-yellow';
                                                break;
                                            default:
                                                virusId = 'virus-unknown';
                                        }
                                        return <button key={i} className='virus-unit' id={virusId}
                                                       onClick={() => {
                                                           if (!waitingForDestination) {
                                                               handleRemoveVirus(virus.virusId, city.nombreOriginal);
                                                           }
                                                       }}></button>
                                    })
                                ))}
                            </div>

                            {players
                                .filter(player => player.cityName.trim()
                                    .replace(/\s+/g, '') // Elimina espacios
                                    .toLowerCase() === city.name)
                                .map(player => (
                                    <div
                                        key={player.id}
                                        className={`pawn ${pawnTypes[player.name.toLowerCase()]}`}
                                        style={{
                                            backgroundImage: `url('/${pawnColors[player.name.toLowerCase()] || 'PeonGris.png'}')`
                                        }}
                                    ></div>
                                ))}
                        </div>
                    ))}
                </div>

                <div className={`chat-container ${isChatVisible ? '' : 'hidden'}`}>
                    <div className="chat-header">
                        <h2>Chat</h2>
                    </div>
                    <div className="chat-box">
                        {messages.map((msg, index) => (
                            <div
                                key={index}
                                className={msg.username === currentUser.username ? 'my-message' : 'other-message'}
                            >
                                <span>
                                    {msg.username}: {msg.message}
                                    ({new Date(msg.timestamp).toLocaleString('en-GB', {
                                    timeZone: 'Europe/Madrid',
                                    hour: '2-digit',
                                    minute: '2-digit'
                                })})
                                </span>
                            </div>
                        ))}
                    </div>
                    <div className="chat-input">
                        <input
                            type="text"
                            value={newMessage}
                            onChange={(e) => setNewMessage(e.target.value)}
                            onKeyDown={handleKeyPress}
                            placeholder="Escribe tu mensaje..."
                            disabled={isCurrentUserNotInUsers}
                        />
                        <button
                            onClick={handleSendMessage}
                            disabled={isCurrentUserNotInUsers}
                        >
                            <FontAwesomeIcon icon={faPaperPlane}/>
                        </button>
                    </div>
                </div>
                {infection_div}
                {outbreak_div}
                {vaccines_div}

                <div id="players-card-deck"></div>
                <div id="discarded-card-deck"></div>
                <div id="infection-card-deck"></div>
            </div>

            <button className={`toggle-chat-button ${isChatVisible ? 'chat-visible' : ''}`}
                    onClick={toggleChatVisibility}>
                <FontAwesomeIcon icon={isChatVisible ? faEyeSlash : faEye}/>
                {newMessageAlert && !isChatVisible && <span className="chat-alert">!</span>}
            </button>

            <div className="players-info">
                {players.map(player => (
                    <div key={player.id}>
                        {player.userId === currentUser.id &&
                            <div className={`cards-container ${animatingCards ? 'animating' : ''}`}>
                                <ul>
                                    {player.cards.map((card, index) => (
                                        <li
                                            key={card.id}
                                            style={{
                                                animationDelay: `${index * 0.3}s`, // Retraso escalonado
                                            }}
                                            className={`card ${animatingCards ? 'card-dealing-animation' : ''}`} // Nueva clase para animación de reparto
                                        >
                                            <button onClick={() => handleCardClick(card)} className="card-button">
                                                <img src={card.image} alt={card.name} className="card-image"/>
                                            </button>
                                        </li>
                                    ))}
                                </ul>
                            </div>}
                    </div>
                ))}
            </div>
            <div className="players-info">
                {isCurrentUserNotInUsers && (
                    <>
                        <button className="semiluna-left" onClick={decrementPlayerIndex}>&larr;</button>
                        <div className="spectated-player-name">
                            {players.length > 0 && `Spectating: ${players[currentPlayerIndex].name}`}
                        </div>
                        <button className="semiluna-right" onClick={incrementPlayerIndex}>&rarr;</button>
                        {players.length > 0 && (
                            <div key={players[currentPlayerIndex].id}>
                                <div className="cards-container">
                                    <ul>
                                        {players[currentPlayerIndex].cards.map((card, index) => (
                                            <li key={index}>
                                                <img src={card.image} alt={card.name} className="card-image"/>
                                            </li>
                                        ))}
                                    </ul>
                                </div>
                            </div>
                        )}
                    </>
                )}
            </div>

            <button className={`character-actions-info-button ${userCharacter}`} onClick={() => setShowCharacterAndActionsInfoModal(true)}>
                Show Character and Actions Info
            </button>

            <CharacterAndActionsInfoModal
                currentUser={currentUser}
                players={players}
                isVisible={showCharacterAndActionsInfoModal}
                toggle={() => setShowCharacterAndActionsInfoModal(!showCharacterAndActionsInfoModal)}
            />
            <NotificationModal
                message={notification.message}
                error={notification.error}
                isVisible={notification.show}
                toggle={() => setNotification({show: false, message: '', error: false})}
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
                cards={players && players.length > 0 ? players.find(player => player.userId === currentUser.id)?.cards || [] : []}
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
            <AchievementUnlockedModal
                isVisible={showAchievementUnlockedModal}
                toggle={() => {
                    handleSetAchievementSeen(currentUser.id);
                    setShowAchievementUnlockedModal(false);
                }}
                achievement={achievement}
            />
            <InitiateTradeModal
                isVisible={showInitiateTradeModal}
                handleClose={handleInitiateTradeModal}
                players={players}
                currentCity={actualPlayerTurn ? actualPlayerTurn.cityName : ''}
                handlePlayerSelect={handlePlayerSelectExchange}
                actualPlayerTurn={actualPlayerTurn}
            />
            <SelectPlayerModal
                isVisible={showPlayerModal}
                handleClose={() => setShowPlayerModal(false)}
                players={players.filter(player => player.userId !== currentUser.id)} // Excluye al jugador actual
                handlePlayerSelect={handlePlayerSelection}
            />
            <CardSelectionModal
                isVisible={showCardSelectionModal}
                handleClose={() => setShowCardSelectionModal(false)}
                handleCardSelect={handleCardSelectionExchange}
                cards={actualPlayerTurn ? actualPlayerTurn.cards : []}
                selectedCards={selectedCards}
                confirmTrade={confirmTrade}
                character={actualPlayerTurn ? actualPlayerTurn : ''}
                handleCardDeselect={handleCardDeselection}
            />
            {isExchangeModalVisible && exchangeRequest && (
                <ExchangeModal
                    isVisible={isExchangeModalVisible}
                    sender={players.find(player => player.id === exchangeRequest.senderId)}
                    card={actualPlayerTurn.cards.find(card => card.id === exchangeRequest.cardId)}
                    handleAcceptTrade={handleAcceptTrade}
                    handleRejectTrade={handleRejectTrade}
                    onClose={()=>setExchangeModalVisible(false)}
                />
            )}
            <SelectPlayerToMoveRequestModal
                isVisible={showSelectPlayerToMoveRequestModal}
                handleClose={() => setShowSelectPlayerToMoveRequestModal(false)}
                players={players}
                handlePlayerSelectToMove={handlePlayerSelectForMoveRequest}
            />
            <InitiateMoveRequestModal
                isVisible={showInitiateMoveRequestModal}
                handleClose={toggleInitiateMoveRequestModal}
                cities={citiesToMoveCharacter}
                handleCitySelect={handleMoveRequest}
            />
            {isMoveRequestModalVisible && moveRequest && (
                <MoveRequestModal
                    isVisible={isMoveRequestModalVisible}
                    sender={players.find(player => player.id === moveRequest.senderId)}
                    city={citiesNP.find(city => city.id === moveRequest.cityId)}
                    handleAcceptMoveR={handleAcceptMoveRequest}
                    handleRejectMoveR={handleRejectMoveRequest}
                    onClose={()=>setMoveRequestModalVisible(false)}
                />
            )}
        </div>
    );
}

function getInfection(infection) {
    return (
        <div className="infectionIndexesWrapper">
            <div className="infectionIndexes">
                {[...Array(4)].map((_, index) => (
                    <div key={`infection${index + 1}`} id={`infection${index + 1}`} className="infection" style={
                        index + 1 === infection ? {} : {display: 'none'}
                    }></div>
                ))}
            </div>
        </div>
    )
}

function getOutbreak(outbreak) {

    return (
        <div id="outbreakIndexes">
            {[...Array(5)].map((_, index) => (
                <div key={`outbreak${index}`} id={`outbreak${index}`} className="outbreak" style={
                    index === outbreak ? {} : {display: 'none'}
                }></div>
            ))}
        </div>
    )
}

function getVaccines(red, yellow, blue) {
    return (
        <div id='vaccines'>
            <div key='Red' id='vaccineRed' className="vaccine" style={red ? {} : {display:'none'}}></div>
            <div key='Yellow' id='vaccineYellow' className="vaccine" style={yellow ? {} : {display:'none'}}></div>
            <div key='Blue' id='vaccineBlue' className="vaccine" style={blue ? {} : {display:'none'}}></div>
        </div>
    )
}
