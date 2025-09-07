import React, { useEffect, useState } from 'react';
import '../static/css/game/match.css';

export default function GameTimer({ startTime }) {
    const [elapsedTime, setElapsedTime] = useState(0);

    useEffect(() => {
        const start = new Date(startTime).getTime();
        const interval = setInterval(() => {
            const now = new Date().getTime();
            setElapsedTime(Math.floor((now - start) / 1000)); // Tiempo en segundos
        }, 1000);

        return () => clearInterval(interval);
    }, [startTime]);

    const formatTime = (seconds) => {
        const h = Math.floor(seconds / 3600);
        const m = Math.floor((seconds % 3600) / 60);
        const s = seconds % 60;
        return `${h}h ${m}m ${s}s`;
    };

    return (
        <div className="timer-container">
            <h2>{formatTime(elapsedTime)}</h2>
        </div>
    );
}
