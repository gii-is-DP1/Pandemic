import { useNavigate } from 'react-router-dom';
import { Button, Table, FormGroup, Input } from 'reactstrap';
import React, { useEffect, useState } from 'react';
import tokenService from '../services/token.service';
import '../static/css/lobbies/lobbyListing.css';
import "../static/css/lobbies/lobbyGeneral.css";
import PaginationComponent from "../util/PaginationComponent";

const jwt = tokenService.getLocalAccessToken();
const currentUser = tokenService.getUser();

export default function LobbyListing() {
    const [message, setMessage] = useState(null);
    const [visible, setVisible] = useState(false);
    const [lobbies, setLobbies] = useState([]);
    const [lobbyCode, setLobbyCode] = useState('');
    const [currentPage, setCurrentPage] = useState(0);
    const [totalPages, setTotalPages] = useState(0);
    const [pageSize, setPageSize] = useState(10); // Default page size
    const navigate = useNavigate();

    useEffect(() => {
        const fetchLobbies = async (page = 0, size = 10) => {
            try {
                const response = await fetch(`/api/v1/games/lobbies?page=${page}&size=${size}`, {
                    method: 'GET',
                    headers: {
                        Authorization: `Bearer ${jwt}`,
                        Accept: 'application/json',
                    },
                });
                if (response.ok) {
                    const data = await response.json();
                    setLobbies(data.content);
                    setCurrentPage(data.number);
                    setTotalPages(data.totalPages);
                } else {
                    setMessage('Failed to fetch lobbies');
                    setVisible(true);
                }
            } catch (error) {
                setMessage(error.message);
                setVisible(true);
            }
        };

        fetchLobbies(currentPage, pageSize);
    }, [currentPage, pageSize]);

    const handleJoin = async (game) => {
        const isUserInLobby = game.match.some(user => user.id === currentUser.id);

        if (isUserInLobby) {
            navigate(`/lobbies/${game.id}`);
        } else {
            try {
                const response = await fetch(`/api/v1/games/lobbies/${game.id}/join`, {
                    method: 'POST',
                    headers: {
                        Authorization: `Bearer ${jwt}`,
                        Accept: 'application/json',
                        'Content-Type': 'application/json',
                    },
                });

                if (response.ok) {
                    navigate(`/lobbies/${game.id}`);
                } else {
                    const data = await response.json();
                    setMessage(data.message);
                    setVisible(true);
                }
            } catch (error) {
                setMessage(error.message);
                setVisible(true);
            }
        }
    };

    const handleJoinPrivateLobby = async () => {
        if (!lobbyCode) {
            setMessage("Please enter a lobby code");
            setVisible(true);
            return;
        }
        try {
            const response = await fetch(`/api/v1/games/lobbies/${lobbyCode}/jn`, {
                method: 'POST',
                headers: {
                    Authorization: `Bearer ${jwt}`,
                    Accept: 'application/json',
                    'Content-Type': 'application/json',
                },
            });
            console.log(response);
            if (response.ok) {
                const gameId = await response.json();
                navigate(`/lobbies/${gameId}`);
            } else {
                setMessage('Lobby not found');
                setVisible(true);
            }
        } catch (error) {
            setMessage(error.message);
            setVisible(true);
        }
    };

    const handlePageChange = (page) => {
        setCurrentPage(page);
    };

    const handlePageSizeChange = (e) => {
        setPageSize(Number(e.target.value));
        setCurrentPage(0); // Reset to first page when page size changes
    };

    const lobbyList = Array.isArray(lobbies) ? lobbies.map((game) => (
        <tr key={game.id}>
            <td className="text-center">{game.name}</td>
            <td className="text-center">{game.difficulty}</td>
            <td className="text-center">{game.match ? game.match.length + "/4" : 0}</td>
            <td className={"text-center join-lobby-column"}>
                <Button
                    outline
                    className="join-lobby-button lgs"
                    onClick={() => handleJoin(game)}
                >Join Lobby</Button>
            </td>
        </tr>
    )) : [];

    return (
        <div className="lobby-bg-photo">
            <div className="lobby-bg-color">
                <div className="lobby-listing-content">
                    <h1 className="text-center lgs">Lobbies Available</h1>
                    <div>
                        <label htmlFor="pageSize">Lobbies per page: </label>
                        <select id="pageSize" value={pageSize} onChange={handlePageSizeChange}>
                            <option value={5}>5</option>
                            <option value={10}>10</option>
                            <option value={20}>20</option>
                            <option value={50}>50</option>
                        </select>
                    </div>
                    <FormGroup className="text-center">
                        <Input
                            type="text"
                            placeholder="Enter Lobby Code"
                            value={lobbyCode}
                            onChange={(e) => setLobbyCode(e.target.value)}
                        />
                        <Button onClick={handleJoinPrivateLobby} color="primary" className="mt-2">
                            Join Private Lobby
                        </Button>
                    </FormGroup>
                    {visible && <div className="alert alert-danger">{message}</div>}

                        <Table aria-label="lobbies" className="mt-4">
                            <thead>
                            <tr id="table-head">
                                <th className="text-center lgs" id="lobby-name-column">Name</th>
                                <th className="text-center lgs" id="lobby-diff-column">Difficulty</th>
                                <th className="text-center lgs" id="lobby-pls-column">Players</th>
                                <th className="text-center"></th>
                            </tr>
                            </thead>
                            <tbody>{lobbyList}</tbody>
                        </Table>
                        <PaginationComponent
                            currentPage={currentPage}
                            totalPages={totalPages}
                            handlePageChange={handlePageChange}
                        />

                </div>
            </div>
        </div>
    );
}
