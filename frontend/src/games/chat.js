import {FontAwesomeIcon} from "@fortawesome/react-fontawesome";
import {faEye, faEyeSlash, faPaperPlane} from "@fortawesome/free-solid-svg-icons";
import React from "react";
import NotificationModal from "../util/NotificationModal";


export default function renderChatContainer(matchUpdates) {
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
        if (!isChatVisible) {
            setNewMessageAlert(false);
        }
    };

    return (
        <div className={"chat-container-super"}>
            <NotificationModal
                message={notification.message}
                error={notification.error}
                isVisible={notification.show}
                toggle={() => setNotification({show: false, message: '', error: false})}
            />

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
                    />
                    <button onClick={handleSendMessage}>
                        <FontAwesomeIcon icon={faPaperPlane}/>
                    </button>
                </div>
            </div>
            <button className={`toggle-chat-button ${isChatVisible ? 'chat-visible' : ''}`}
                    onClick={toggleChatVisibility}>
                <FontAwesomeIcon icon={isChatVisible ? faEyeSlash : faEye}/>
                {newMessageAlert && !isChatVisible && <span className="chat-alert">!</span>}
            </button>
        </div>
    )
}



