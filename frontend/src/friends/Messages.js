import React, { useState, useEffect } from 'react';
import axios from 'axios';
import tokenService from '../services/token.service';
import NotificationModal from '../util/NotificationModal';
import '../static/css/friends/Modal.css';
import '../static/css/friends/Messages.css';
import { useNavigate } from "react-router-dom";

const Messages = () => {
    const [friendRequests, setFriendRequests] = useState([]);
    const [sentRequests, setSentRequests] = useState([]);
    const [notification, setNotification] = useState({ show: false, message: '', error: false });
    const [receivedGameInvitations, setReceivedGameInvitations] = useState([]);
    const userId = tokenService.getUser().id;
    const token = tokenService.getLocalAccessToken();
    const navigate = useNavigate();

    const fetchFriendRequests = async () => {
        try {
            const response = await axios.get(`api/v1/friend-requests/received/${userId}`, {
                headers: {
                    Authorization: `Bearer ${token}`
                }
            });
            setFriendRequests(response.data);
        } catch (error) {
            setNotification({
                show: true,
                message: `Error fetching friend requests: ${error.response.data.message}`,
                error: true
            });
        }
    };

    const fetchSentRequests = async () => {
        try {
            const response = await axios.get(`api/v1/friend-requests/sent/${userId}`, {
                headers: {
                    Authorization: `Bearer ${token}`
                }
            });
            setSentRequests(response.data);
        } catch (error) {
            setNotification({
                show: true,
                message: `Error fetching sent friend requests: ${error.response.data.message}`,
                error: true
            });
        }
    };

    const fetchReceivedGameInvitations = async () => {
        try {
            const response = await axios.get(`api/v1/users/${userId}/invitations`, {
                headers: {
                    Authorization: `Bearer ${token}`
                }
            });
            setReceivedGameInvitations(response.data);
        } catch (error) {
            setNotification({
                show: true,
                message: `Error fetching received game invitations: ${error.response.data.message}`,
                error: true
            });
        }
    };

    const handleAcceptRequest = async (requestId) => {
        try {
            await axios.put(`/api/v1/friend-requests/accept/${requestId}`, "\"ACCEPTED\"", {
                headers: {
                    Authorization: `Bearer ${token}`,
                    'Content-Type': 'application/json'
                }
            });
            setNotification({ show: true, message: 'Friend request accepted successfully!', error: false });
            fetchFriendRequests();
        } catch (error) {
            setNotification({
                show: true,
                message: `Error accepting friend request: ${error.response.data.message}`,
                error: true
            });
        }
    };

    const handleRejectRequest = async (requestId) => {
        try {
            await axios.put(`/api/v1/friend-requests/reject/${requestId}`, "\"REJECTED\"", {
                headers: {
                    Authorization: `Bearer ${token}`,
                    'Content-Type': 'application/json'
                }
            });
            setNotification({ show: true, message: 'Friend request rejected successfully!', error: false });
            fetchFriendRequests();
        } catch (error) {
            setNotification({
                show: true,
                message: `Error rejecting friend request: ${error.response.data.message}`,
                error: true
            });
        }
    };

    const handleDeleteSentRequest = async (requestId) => {
        try {
            await axios.delete(`/api/v1/friend-requests/delete/${requestId}`, {
                headers: {
                    Authorization: `Bearer ${token}`
                }
            });
            setNotification({ show: true, message: 'Sent friend request deleted successfully!', error: false });
            fetchSentRequests();
        } catch (error) {
            setNotification({
                show: true,
                message: `Error deleting sent friend request: ${error.response.data.message}`,
                error: true
            });
        }
    };

    const handleDeleteInvitation = async (invitationId) => {
        try {
            await axios.delete(`/api/v1/users/invitations/${invitationId}/remove`, {
                headers: {
                    Authorization: `Bearer ${token}`
                }
            });
            setNotification({ show: true, message: 'Invitation deleted successfully!', error: false });
            fetchReceivedGameInvitations();
        } catch (error) {
            setNotification({
                show: true,
                message: `Error deleting invitation: ${error.response.data.message}`,
                error: true
            });
        }
    };

    const joinGame = async (gameId, token) => {
        const response = await fetch(`/api/v1/games/lobbies/${gameId}/join`, {
            method: 'POST',
            headers: {
                Authorization: `Bearer ${token}`,
                Accept: 'application/json',
                'Content-Type': 'application/json',
            },
        });

        if (!response.ok) {
            throw new Error(`Error joining game: ${response.statusText}`);
        }
    };

    const handleAcceptInvitation = async (request) => {
        try {
            const game = await axios.get(`/api/v1/games/containsUser/${request.senderUserName}`, {
                headers: {
                    Authorization: `Bearer ${token}`
                }
            });

            const isUserInLobby = Array.isArray(game.data.match) && game.data.match.some(user => user.id === userId);

            if (isUserInLobby) {
                navigate(`/lobbies/${game.data.id}`);
            } else {
                await joinGame(game.data.id, token);
                navigate(`/lobbies/${game.data.id}`);
            }
        } catch (error) {
            setNotification({
                show: true,
                message: error.message,
                error: true
            });
        }
    };

    useEffect(() => {
        fetchFriendRequests();
        fetchSentRequests();
        fetchReceivedGameInvitations();
    }, [userId]);

    return (
        <div className="friend-requests-container">
            <h2>Received Friend Requests</h2>
            <ul>
                {friendRequests.map(request => (
                    <li key={request.id}>
                        <span className="request-text">
                            {request.sender && request.sender.username} sent you a friend request.
                        </span>
                        <button
                            className="accept-btn"
                            onClick={() => handleAcceptRequest(request.id)}
                        >
                            Accept
                        </button>
                        <button
                            className="reject-btn"
                            onClick={() => handleRejectRequest(request.id)}
                        >
                            Reject
                        </button>
                    </li>
                ))}
            </ul>

            <h2>Sent Friend Requests</h2>
            <ul>
                {sentRequests.map(request => (
                    <li key={request.id}>
                        <span className="request-text">
                            {request.receiverUsername}{' '}
                            {request.status === 'PENDING' ? 'did not answer your friend request yet' :
                                request.status === 'ACCEPTED' ? 'accepted your friend request' : 'rejected your friend request'}.
                        </span>
                        {request.status !== 'PENDING' && (
                            <button
                                className="delete-btn"
                                onClick={() => handleDeleteSentRequest(request.id)}
                            >
                                Delete
                            </button>
                        )}
                    </li>
                ))}
            </ul>
            <h2>Received Game Invitations</h2>
            <ul>
                {receivedGameInvitations.map(invitation => (
                    <li key={invitation.id}>
                        <span className="request-text">
                            {invitation.senderUserName} invited you to a game, the code is {invitation.message}.
                        </span>
                        <button
                            className="reject-btn"
                            onClick={() => handleDeleteInvitation(invitation.id)}
                        >
                            Delete message
                        </button>
                        <button
                            className="accept-joining-btn"
                            onClick={() => handleAcceptInvitation(invitation)}
                        >
                            Accept invitation
                        </button>
                    </li>
                ))}
            </ul>
            <NotificationModal
                message={notification.message}
                error={notification.error}
                isVisible={notification.show}
                toggle={() => setNotification({ show: false, message: '', error: false })}
            />
        </div>
    );
};

export default Messages;
