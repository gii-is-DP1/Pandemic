import React, { useEffect, useState } from "react";
import tokenService from "../services/token.service";
import { useParams } from "react-router-dom";
import "../static/css/achievements/StatisticsList.css";
import getErrorModal from "../util/getErrorModal";

// Íconos de React Icons
import { FaGamepad, FaTrophy, FaRunning, FaVirus, FaMapMarkedAlt, FaChartPie, FaClock } from "react-icons/fa";
import { MdFlight, MdVaccines } from "react-icons/md";
import { GiCardExchange, GiCardRandom } from "react-icons/gi";
import { BsBarChart } from "react-icons/bs";

const jwt = tokenService.getLocalAccessToken();

// Mapeo de íconos
const STAT_ICONS = {
  totalMatches: <FaGamepad />,
  winMatchesAverage: <FaTrophy />,
  leftMatchesAverage: <FaRunning />,
  timesMovedNeighbouringCity: <FaMapMarkedAlt />,
  timesDirectFlight: <MdFlight />,
  timesCharterFlight: <MdFlight />,
  virusesRemoved: <FaVirus />,
  cityCardsPlayed: <GiCardRandom />,
  eventCardsPlayed: <GiCardExchange />,
  infectionsCardDrawn: <FaVirus />,
  crisisCardDrawn: <FaChartPie />,
  epidemicCardDrawn: <FaChartPie />,
  cityCardDrawn: <GiCardRandom />,
  eventCardDrawn: <GiCardExchange />,
  vaccinesDiscovered: <MdVaccines />,
  cardsDiscarded: <GiCardExchange />,
  cardsExchanged: <GiCardExchange />,
  totalMinutesPlayed: <FaClock />,
  firstTurns: <BsBarChart />,
  lastTurns: <BsBarChart />,
  playersMoved: <FaRunning />,
  averageTimesMedic: <MdVaccines />,
  averageTimesResearcher: <FaMapMarkedAlt />,
  averageTimesGeneralist: <FaGamepad />,
  averageTimesDispatcher: <FaMapMarkedAlt />,
  difficultyMostPlayed: <FaTrophy />,
};

// Función para transformar el ID
const transformId = (id) => {
  const base64 = btoa(id);
  return base64
    .replace(/=/g, "")
    .replace(/\+/g, "A")
    .replace(/\//g, "B");
};

export default function StatisticsList() {
  const { userId } = useParams();
  const [statistics, setStatistics] = useState([]);
  const [message, setMessage] = useState(null);
  const [visible, setVisible] = useState(false);
  const [user, setUser] = useState({});
  const [profileImageUrl, setProfileImageUrl] = useState("https://via.placeholder.com/150");

  useEffect(() => {
    const fetchUser = async () => {
      const response = await fetch(`/api/v1/users/${userId}`, {
        headers: { Authorization: `Bearer ${jwt}` },
      });
      const data = await response.json();
      setUser(data);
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

    const fetchStatistics = async () => {
      try {
        const response = await fetch(`/api/v1/statistics/${userId}`, {
          headers: { Authorization: `Bearer ${jwt}` },
        });
        const data = await response.json();
        setStatistics(data);
      } catch (error) {
        setMessage(error.message);
        setVisible(true);
      }
    };

    fetchStatistics();
    fetchUser();
    fetchProfileImageUrl(user.profileImage).then(setProfileImageUrl);
  }, [userId, user.profileImage]);

  const modal = getErrorModal(setVisible, visible, message);

  return (
    <div className="stats-module stats-page">
      {modal}

      {/* Información del usuario */}
      <div className="user-info-container">
        <img src={profileImageUrl} alt="profile" className="user-profile-image" />
        <span className="user-name">{user.username}</span>
        <span className="user-id">ID: {transformId(userId)}</span> {/* ID transformado */}
      </div>

      {/* Contenedor de estadísticas */}
      <div className="statistics-container">
        <div className="statistics-cards">
          {Object.entries(statistics).map(([key, value]) => {
            if (key.toLowerCase() === "id") {
              return (
                <div className="card-statistics" key={key}>
                  <h3>{STAT_ICONS[key] || <FaGamepad />} Id</h3>
                  <p>{transformId(userId)}</p> {/* Mostramos el ID transformado */}
                </div>
              );
            }

            return (
              <div className="card-statistics" key={key}>
                <h3>
                  {STAT_ICONS[key] || <FaGamepad />}
                  {key.replace(/([A-Z])/g, " $1").replace(/^./, (str) => str.toUpperCase())}
                </h3>
                <p>
                  {typeof value === "number" && key.includes("Average") ? (value * 100).toFixed(2) + "%" : value}
                </p>
              </div>
            );
          })}
        </div>
      </div>
    </div>
  );
}
