import React, { useEffect, useState } from "react";
import tokenService from "../../services/token.service";
import PaginationComponent from "../../util/PaginationComponent";
import { Table } from "reactstrap";
import "../../static/css/admin/InProgressGamesAdmin.css";
const InProgressGamesAdmin = () => {
    const [games, setGames] = useState([]);
    const [currentPage, setCurrentPage] = useState(0);
    const [totalPages, setTotalPages] = useState(0);
    const [pageSize, setPageSize] = useState(10);

    useEffect(() => {
        const jwt = tokenService.getLocalAccessToken();
        const fetchGamesInProgress = async (page = 0, size = 10) => {
            try {
                const response = await fetch(`/api/v1/games/progress/${tokenService.getUser().id}?page=${page}&size=${size}`, {
                    headers: { Authorization: `Bearer ${jwt}` },
                });
                const data = await response.json();
                setGames(data.content);
                setTotalPages(data.totalPages);
            } catch (error) {
                console.error("Error fetching finished games:", error);
                setGames([]);
            }
        };

        fetchGamesInProgress(currentPage, pageSize);
    }, [currentPage, pageSize]);

    const handlePageChange = (page) => {
        setCurrentPage(page);
    };

    const handlePageSizeChange = (e) => {
        setPageSize(Number(e.target.value));
        setCurrentPage(0);
    };

    return (
        <div className="in-progress-admin inprogress-bg-photo">
            <div className="inprogress-bg-color">
                <div className="in-progress-container">
                    <h1 className="title">Games in Progress</h1>
                    <div className="page-size-container">
                        <label htmlFor="pageSize" className="page-size-label">Games per page: </label>
                        <select
                            id="pageSize"
                            value={pageSize}
                            onChange={handlePageSizeChange}
                            className="page-size-select"
                        >
                            <option value={5}>5</option>
                            <option value={10}>10</option>
                            <option value={20}>20</option>
                            <option value={50}>50</option>
                        </select>
                    </div>
                    {games.length > 0 ? (
                        <>
                            <Table className="modern-table">
                                <thead>
                                <tr>
                                    <th className={"inprogress-name-button"}>Name</th>
                                    <th className={"inprogress-difficulty-button"}>Difficulty</th>
                                    <th className={"inprogress-players-button"}>Players</th>
                                    <th className={"inprogress-duration-button"}>Start Time</th>
                                    <th className={"watchgame-button-column"}></th>
                                </tr>
                                </thead>
                                <tbody>
                                {games.map((game) => (
                                    <tr key={game.id}>
                                        <td>{game.name}</td>
                                        <td>{game.difficulty}</td>
                                        <td>{game.match.join(", ")}</td>
                                        <td>{new Date(game.startTime).toLocaleString()}</td>
                                        <td className={"watchgame-button"}>
                                            <a href={'/game/' + game.id}>Watch Game</a>
                                        </td>
                                    </tr>
                                ))}
                                </tbody>
                            </Table>
                            <PaginationComponent
                                currentPage={currentPage}
                                totalPages={totalPages}
                                handlePageChange={handlePageChange}
                            />
                        </>
                    ) : (
                        <p className="no-games-message">No games in progress found.</p>
                    )}
                </div>
            </div>
        </div>
    );
};

export default InProgressGamesAdmin;
