
import React from 'react';
import { Table } from 'reactstrap';
import '../static/css/admin/gameTable.css';

const GameTable = ({ games, className }) => {
    const formatDuration = (duration) => {
        const match = duration.match(/PT(\d+H)?(\d+M)?(\d+(\.\d+)?S)?/);
        const hours = match[1] ? parseInt(match[1].replace("H", ""), 10) : 0;
        const minutes = match[2] ? parseInt(match[2].replace("M", ""), 10) : 0;
        const seconds = match[3] ? parseFloat(match[3].replace("S", "")) : 0;
        return `${hours}h ${minutes}m ${seconds.toFixed(0)}s`;
    };

    return (
        <Table className={`profile-table-${className}`}>
            <thead>
            <tr>
                <th>Name</th>
                <th>Difficulty</th>
                <th>Match</th>
                <th>Victory</th>
                <th>Start Time</th>
                <th>End Time</th>
                <th>Duration</th>
            </tr>
            </thead>
            <tbody>
            {games.map((game) => (
                <tr key={game.id}>
                    <td>{game.name}</td>
                    <td>{game.difficulty}</td>
                    <td>{game.match.join(", ")}</td>
                    <td>{game.victory ? "Yes" : "No"}</td>
                    <td>{new Date(game.startTime).toLocaleString()}</td>
                    <td>{new Date(game.endTime).toLocaleString()}</td>
                    <td>{formatDuration(game.duration)}</td>
                </tr>
            ))}
            </tbody>
        </Table>
    );
};

export default GameTable;
