import React, { useState, useEffect } from 'react';
import axios from 'axios';
import SearchBar from '../util/SearchBar';
import tokenService from '../services/token.service';
import ConfirmationModal from '../util/ConfirmationModal';
import NotificationModal from '../util/NotificationModal';
import '../static/css/friends/FriendsListing.css';
import {useNavigate} from 'react-router-dom';

const FriendsListing = () => {
    const [friends, setFriends] = useState([]);
    const [users, setUsers] = useState([]);
    const [selectedFriend, setSelectedFriend] = useState(null);
    const [showConfirmationModal, setShowConfirmationModal] = useState(false);
    const [notification, setNotification] = useState({ show: false, message: '', error: false });
    const userId = tokenService.getUser().id;
    const token = tokenService.getLocalAccessToken();
    const navigate = useNavigate();

    const fetchFriends = async () => {
        try {
            const response = await axios.get(`/api/v1/users/${userId}/friends`, {
                headers: {
                    Authorization: `Bearer ${token}`
                }
            });
            setFriends(response.data);
        } catch (error) {
            console.error('Error fetching friends:', error);
        }
    };

    const handleSearchResults = (results) => {
        setUsers(results);
    };

    const handleRemoveFriend = (friend) => {
        setSelectedFriend(friend);
        setShowConfirmationModal(true);
    };

    const confirmRemoveFriend = async () => {
        try {
            await axios.delete(`/api/v1/users/${userId}/friends/${selectedFriend.id}/remove`, {
                headers: {
                    Authorization: `Bearer ${token}`
                }
            });
            setNotification({ show: true, message: 'Friend removed successfully!', error: false });
            fetchFriends();
        } catch (error) {
            setNotification({ show: true, message: `Error removing friend: ${error.response.data.message}`, error: true });
        } finally {
            setShowConfirmationModal(false);
        }
    };

    const handleSendFriendRequest = async (user) => {
        try {
            await axios.post(`/api/v1/friend-requests/send/${userId}/${user.id}`, {}, {
                headers: {
                    Authorization: `Bearer ${token}`
                }
            });
            setNotification({ show: true, message: 'Friend request sent successfully!', error: false });
        } catch (error) {
            setNotification({ show: true, message: `Error sending friend request: ${error.response.data.message}`, error: true });
        }
    };
    const handleViewFriendStats = (friendId) => {
        navigate(`/statistics/${friendId}`);
    }

    useEffect(() => {
        fetchFriends();
    }, [userId]);

    return (
        <div className="friends-listing-container">
            <SearchBar userId={userId} token={token} onResults={handleSearchResults} />
            <ul className={users.length > 0 ? 'user-list' : 'friend-list'}>
                {users.length > 0 ? (
                    users.map(user => (
                        <li key={user.id} className="user-item">
                            <span className="user-username">{user.username}</span>
                            <button className="action-button" onClick={() => handleSendFriendRequest(user)}>
                                Send Friend Request
                            </button>
                        </li>
                    ))
                ) : (
                    friends.map(friend => (
                        <li key={friend.id} className="friend-item">
                            <span className="friend-username">{friend.username}</span>
                            <button className="action-button action-button-remove" onClick={() => handleRemoveFriend(friend)}>
                                Remove Friend
                            </button>
                            <button className="action-button action-button-stats" onClick={() => handleViewFriendStats(friend.id)}>
                                View Stats
                            </button>
                        </li>
                    ))
                )}
            </ul>
            <ConfirmationModal
                message={`Are you sure you want to remove ${selectedFriend?.username} as a friend?`}
                onConfirm={confirmRemoveFriend}
                onCancel={() => setShowConfirmationModal(false)}
                isVisible={showConfirmationModal}
                toggle={() => setShowConfirmationModal(false)}
            />
            <NotificationModal
                message={notification.message}
                error={notification.error}
                isVisible={notification.show}
                toggle={() => setNotification({ show: false, message: '', error: false })}
            />
        </div>
    );
};

export default FriendsListing;
