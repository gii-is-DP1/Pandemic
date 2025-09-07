import React, { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import tokenService from "../services/token.service";
import getErrorModal from "../util/getErrorModal";
import "../static/css/achievements/TopWinners.css"; // Asegúrate de que la ruta es correcta

export default function TopWinners() {
  const [topWinners, setTopWinners] = useState([]);
  const jwt = tokenService.getLocalAccessToken();
  const navigate = useNavigate();
  const [message, setMessage] = useState(null);
  const [visible, setVisible] = useState(false);

  useEffect(() => {
    const fetchTopWinners = async () => {
      try {
        const response = await fetch(`/api/v1/users/top10`, {
          headers: { Authorization: `Bearer ${jwt}` },
        });
        if (!response.ok) {
          throw new Error("Error al obtener los ganadores.");
        }
        const data = await response.json();
        const winnersWithImages = await Promise.all(
          data.map(async (winner) => {
            const profileImageUrl = await fetchProfileImageUrl(winner.profileImage);
            return { ...winner, profileImageUrl };
          })
        );
        setTopWinners(winnersWithImages);
      } catch (error) {
        setMessage(error.message);
        setVisible(true);
      }
    };

    const fetchProfileImageUrl = async (path) => {
      if (!path) {
        return "https://via.placeholder.com/150";
      }
      const filename = path.split("uploads\\")[1];
      try {
        const response = await fetch(`/api/v1/images/${filename}`, {
          method: "GET",
          headers: { Authorization: `Bearer ${jwt}` },
        });
        if (response.ok) {
          return URL.createObjectURL(await response.blob());
        } else {
          return "https://via.placeholder.com/150";
        }
      } catch (error) {
        setMessage(error.message);
        setVisible(true);
        return "https://via.placeholder.com/150";
      }
    };

    fetchTopWinners();
  }, [jwt]);

  const modal = getErrorModal(setVisible, visible, message);

  // Separar el primer ganador del resto
  const firstWinner = topWinners[0];
  const otherWinners = topWinners.slice(1);

  return (
    <div className="top-winners-page">
      {modal}

      {/* Encabezado llamativo */}
      <div className="header-section">
        <h1>Top 10 Global Players</h1>
        <p>Discover the legends of the gaming world</p>
      </div>

      {/* Contenedor principal con efecto "glass" y scroll personalizado */}
      <div className="glass-container">
        {/* Primer ganador destacado */}
        {firstWinner && (
          <div
            className={`winner-card first-place`}
            onClick={() => navigate(`/statistics/${firstWinner.id}`)}
          >
            <div className="rank-badge">1</div>
            <img
              src={firstWinner.profileImageUrl}
              alt={`${firstWinner.username}'s Avatar`}
              className="winner-avatar"
            />
            <div className="winner-info">
              <h3 className="winner-username">{firstWinner.username}</h3>
              <p className="winner-ratio">
                Won Matches Average: {(firstWinner.statistics.winMatchesAverage * 100).toFixed(2)}%
              </p>
              {/* Elemento adicional para indicar que es el primero */}
              <span className="first-badge">#1</span>
            </div>
          </div>
        )}

        {/* Otros ganadores */}
        <div className="winners-scroll">
          {otherWinners.map((winner, index) => (
            <div
              className={`winner-card`}
              key={winner.id}
              onClick={() => navigate(`/statistics/${winner.id}`)}
            >
              <div className="rank-badge">{index + 2}</div> {/* Comienza en 2 */}
              <img
                src={winner.profileImageUrl}
                alt={`${winner.username}'s Avatar`}
                className="winner-avatar"
              />
              <div className="winner-info">
                <h3 className="winner-username">{winner.username}</h3>
                <p className="winner-ratio">
                  Won Matches Average: {(winner.statistics.winMatchesAverage * 100).toFixed(2)}%
                </p>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
