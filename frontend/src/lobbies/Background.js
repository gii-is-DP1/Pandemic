import React from 'react';
import '../static/css/lobbies/lobbyVideoBackground.css';

const VideoBackground = () => {
    return (
        <div className="video-container">
            <video className="background-video" autoPlay loop muted>
                <source src="/nasa.mp4" type="video/mp4"/>
            </video>
        </div>
    );
};

export default VideoBackground;
