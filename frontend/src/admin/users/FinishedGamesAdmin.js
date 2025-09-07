import React, { useEffect, useState } from 'react';
import GameTable from '../../util/GameTable';
import PaginationComponent from "../../util/PaginationComponent";
import tokenService from '../../services/token.service';
import '../../static/css/admin/finishedGamesAdmin.css';
const jwt = tokenService.getLocalAccessToken();

const FinishedGamesAdmin = () => {
    const [games, setGames] = useState([]);
    const [currentPage, setCurrentPage] = useState(0);
    const [totalPages, setTotalPages] = useState(0);
    const [pageSize, setPageSize] = useState(10);

    useEffect(() => {
        const fetchFinishedGames = async (page = 0, size = 10) => {
            try {
                const response = await fetch(`/api/v1/games/finished/${tokenService.getUser().id}?page=${page}&size=${size}`, {
                    headers: { Authorization: `Bearer ${jwt}` },
                });
                const data = await response.json();
                setGames(data.content);
                setTotalPages(data.totalPages);
            } catch (error) {
                console.error('Error fetching finished games:', error);
                setGames([]);
            }
        };

        fetchFinishedGames(currentPage, pageSize);
    }, [currentPage, pageSize]);

    const handlePageChange = (page) => {
        setCurrentPage(page);
    };

    const handlePageSizeChange = (e) => {
        setPageSize(Number(e.target.value));
        setCurrentPage(0);
    };

    return (
        <div className="finished-games-admin finished-games-bg-photo">
            <div className="finished-games-bg-color">
                <div className="finished-games-container">
                    <h1 className="finished-games-title">Finished Games</h1>
                    <div className="page-size-selector">
                        <label htmlFor="pageSize" className="finished-games-page-size-label">Games per page: </label>
                        <select
                            id="pageSize"
                            value={pageSize}
                            onChange={handlePageSizeChange}
                            className="finished-games-page-size-select"
                        >
                            <option value={5}>5</option>
                            <option value={10}>10</option>
                            <option value={20}>20</option>
                            <option value={50}>50</option>
                        </select>
                    </div>
                    {games.length > 0 ? (
                        <>
                            <GameTable games={games} className="light" />
                            <PaginationComponent
                                currentPage={currentPage}
                                totalPages={totalPages}
                                handlePageChange={handlePageChange}
                            />
                        </>
                    ) : (
                        <p className="no-games-message">No finished games found.</p>
                    )}

                </div>
            </div>
        </div>
    );
};

export default FinishedGamesAdmin;
