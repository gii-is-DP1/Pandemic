import React, { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { Button, ListGroup, ListGroupItem } from 'reactstrap';
import tokenService from '../services/token.service';
import useWebSocket from '../hooks/useWebSocket';
import '../static/css/lobbies/lobby.css';
import "../static/css/lobbies/lobbyGeneral.css";
import axios from "axios";
import FriendsListingInvitationLobbyModal from "../util/FriendsListingInvitationLobbyModal";
import NotificationModal from '../util/NotificationModal';
import backgroundImage from '../static/images/PandemicFondoHome.gif';

const jwt = tokenService.getLocalAccessToken();
const currentUser = tokenService.getUser();

export default function Lobby() {
    const { gameId } = useParams();
    const [message, setMessage] = useState(null);
    const [visible, setVisible] = useState(false);
    const navigate = useNavigate();
    const [players, setPlayers] = useState([]);
    const [friends, setFriends] = useState([]);
    const userId = tokenService.getUser().id;
    const token = tokenService.getLocalAccessToken();
    const [inviteModalOpen, setInviteModalOpen] = useState(false);
    const [notification, setNotification] = useState({ show: false, message: '', error: false });

    const game = useWebSocket(`/app/lobbies/find`, `/topic/lobby/${gameId}`, gameId);

    const [lobby, setLobby] = useState(null);

    useEffect(() => {
        if (game) {
            setLobby(game);
            if (game.status === "IN_PROGRESS") {
                console.log(lobby);
                navigate(`/game/${gameId}`);
            }
        }
    }, [game, navigate, gameId]);
    useEffect(() => {
        if (game) {
            const fetchFriends = async () => {
                try {
                    const response = await axios.get(`/api/v1/users/${userId}/friends`, {
                        headers: {
                            Authorization: `Bearer ${token}`
                        }
                    });
                    let friendsAvailable = [];
                    friendsAvailable= response.data.filter(friend => !game.match.some(user => user === friend.username))
                    setFriends(friendsAvailable);
                } catch (error) {
                    console.error('Error fetching friends:', error);
                }
            };
            fetchFriends();
        }
    }, [game]);
    const handleLeaveLobby = async () => {
        try {
            const response = await fetch(`/api/v1/games/lobbies/${gameId}/leave`, {
                method: 'POST',
                headers: {
                    Authorization: `Bearer ${jwt}`,
                    Accept: 'application/json',
                    'Content-Type': 'application/json',
                },
            });

            if (response.ok) {
                navigate('/lobbies');
            } else {
                const data = await response.json();
                console.log(data.message)
                setMessage(data.message);
                setVisible(true);
            }
        } catch (error) {
            setMessage(error.message);
            setVisible(true);
        }
    };

    const handleStartGame = async () => {
        try {
            const response = await fetch(`/api/v1/games/lobbies/${gameId}/start`, {
                method: 'POST',
                headers: {
                    Authorization: `Bearer ${jwt}`,
                    Accept: 'application/json',
                    'Content-Type': 'application/json',
                },
            });

            if (response.ok) {
                const responseBody = await response.text();
                try {
                    const updatedGame = JSON.parse(responseBody);
                    console.log(updatedGame);
                    setPlayers(updatedGame.match);
                } catch (jsonError) {

                    setMessage('Failed to parse response JSON');
                    setVisible(true);
                }
            } else {
                const data = await response.json();
                console.log(data)
                setMessage(data.message);
                setVisible(true);
            }
        } catch (err) {
            setMessage(err.message);
            console.log('Fetch error:', err);
            setVisible(true);
        }
    };
    const handleInviteFriend = async (friend) => {
        const invitationData = {
            id: null,
            message: `${game.codeLobby}`,
            senderUserName: currentUser.username.trim(),
            receiverUserName: friend.username.trim()
        };

        try {
            const response = await axios.post(`/api/v1/users/invitations/new`, invitationData, {
                headers: {
                    Authorization: `Bearer ${token}`,
                    'Content-Type': 'application/json'
                }
            });

            if (response.status === 201) {
                setNotification({ show: true, message: 'Friend invited successfully!', error: false });
            } else {
                setNotification({ show: true, message: 'Failed to invite friend.', error: true });
            }
        } catch (error) {
            setNotification({
                show: true,
                message: `Error inviting friend: ${error.response?.data?.message || error.message}`,
                error: true
            });
        }
    };


    if (!game) {
        return <div>Loading...</div>;
    }

    const isCreator = currentUser && game.creatorId === currentUser.id;

    return (
        <div className="lobby-bg-photo">
            <div className="lobby-bg-color">
                <div className="lobby-content">
                    <h1 className="text-center lgs">{game.name}</h1>
                    <h2 className="text-center lgs">Difficulty: {game.difficulty}</h2>
                    <h2 className="text-center lgs">Players: {game.match.length}/4</h2>
                    {game.isPrivate && <h3 className="text-center lgs">Lobby code: {game.codeLobby} </h3>}
                    <ListGroup>
                        {game.match.map((user) => (
                            <ListGroupItem key={user} className="text-center">
                                {user}
                            </ListGroupItem>
                        ))}
                    </ListGroup>
                    <div className="buttons">
                        <Button id="leave-button" className="lgs" onClick={handleLeaveLobby}>Leave Lobby</Button>
                        {message && visible && <div className="alert alert-danger">{message}</div>}
                        {isCreator && game.match.length >= 2 && (
                            <Button id={"start-game"} className="lgs" onClick={handleStartGame}>Start Game</Button>
                        )}

                        {game.isPrivate && (
                            <Button onClick={() => setInviteModalOpen(true)} color="primary"
                                    className="invite-friends-btn">
                                Invite Friends
                            </Button>
                        )}
                    </div>
                </div>
            </div>
            <FriendsListingInvitationLobbyModal
                isVisible={inviteModalOpen}
                toggle={() => setInviteModalOpen(!inviteModalOpen)}
                inviteFriend={handleInviteFriend}
                friends={friends}
            />
            <NotificationModal
                message={notification.message}
                error={notification.error}
                isVisible={notification.show}
                toggle={() => setNotification({show: false, message: '', error: false})}
            />
        </div>
    );
}

