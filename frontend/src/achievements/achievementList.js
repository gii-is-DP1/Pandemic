import React, { useState, useEffect } from "react";
import { Card, CardBody, CardImg, CardTitle, CardText, Button, Row, Col, Progress } from "reactstrap";
import { Link } from "react-router-dom";
import axios from "axios";
import tokenService from "../services/token.service";
import useFetchState from "../util/useFetchState";
import deleteFromList from "../util/deleteFromList";
import "../static/css/achievements/achievementList.css";

const imgnotfound = "https://cdn-icons-png.flaticon.com/512/5778/5778223.png";
const jwt = tokenService.getLocalAccessToken();

export default function AchievementList() {
  const [alerts, setAlerts] = useState([]);
  const [achievements, setAchievements] = useFetchState([], `/api/v1/achievements`, jwt);
  const [userAchievements, setUserAchievements] = useState([]);
  const [userStats, setUserStats] = useState(null);
  const [message, setMessage] = useState(null);
  const [visible, setVisible] = useState(false);
  const [isAdmin, setIsAdmin] = useState(false);

  const currentUser = tokenService.getUser();

  useEffect(() => {
    const fetchUserRole = async () => {
      try {
        const response = await axios.get(`/api/v1/currentUser/role`, {
          headers: { Authorization: `Bearer ${jwt}` },
        });
        if (response.data.role === "ADMIN") setIsAdmin(true);
      } catch (error) {
        console.error("Error fetching user role:", error);
      }
    };
    if (jwt) {
      fetchUserRole();
    }
  }, []);

  useEffect(() => {
    const fetchUserAchievements = async () => {
      if (!currentUser) return;
      try {
        const userID = currentUser.id;
        const response = await axios.get(`/api/v1/users/${userID}/achievements`, {
          headers: { Authorization: `Bearer ${jwt}` },
        });
        setUserAchievements(response.data);
      } catch (error) {
        console.error("Error fetching user achievements:", error);
      }
    };
    fetchUserAchievements();
  }, []);

  useEffect(() => {
    const fetchUserStats = async () => {
      if (!currentUser) return;
      try {
        const userID = currentUser.id;
        const response = await axios.get(`/api/v1/statistics/${userID}`, {
          headers: { Authorization: `Bearer ${jwt}` },
        });
        setUserStats(response.data);
      } catch (error) {
        console.error("Error fetching user stats:", error);
      }
    };
    fetchUserStats();
  }, [currentUser]);

    const getCurrentValueForAchievement = (achievementName) => {
        if (!userStats) return 0;
        switch (achievementName) {
            case "Experiencia basica":
                return userStats.totalMatches || 0;
            case "Explorador":
                return userStats.totalMatches || 0;
            case "Experto":
                return Math.round(userStats.winMatchesAverage * userStats.totalMatches);
            case "Erradicador de Epidemias":
                return userStats.virusesRemoved || 0;
            case "Paso a Paso":
                return userStats.timesMovedNeighbouringCity || 0;
            case "Sobrevolando el Problema":
                return (userStats.timesDirectFlight || 0) + (userStats.timesCharterFlight || 0);
            default:
                return 0;
        }
    };

  return (
    <div className="achievement-container">
      <h1 className="text-center achievement-title">Achievements</h1>
      <div className="achievement-list-scroll">
        <Row className="d-flex align-items-stretch">
          {achievements.map((a) => {
            const isAchieved = userAchievements.some((ua) => ua.id === a.id);
            const currentValue = getCurrentValueForAchievement(a.name);
            const threshold = a.threshold || 0;
            const progressPercent =
              threshold > 0 ? Math.min((currentValue / threshold) * 100, 100) : 0;

            return (
              <Col sm="6" md="4" lg="3" key={a.id} className="mb-4 d-flex">
                <Card
                  className={`achievement-card shadow-lg ${isAchieved ? "achieved" : ""}`}
                  style={{ width: "100%", height: "auto" }}
                >
                  <CardImg
                    top
                    src={a.badgeImage ? a.badgeImage : imgnotfound}
                    alt={a.name}
                    className="achievement-img"
                  />
                  <CardBody>
                    <CardTitle tag="h5" className="text-center" style={{ color: "#ffffff" }}>
                      {a.name}
                    </CardTitle>
                    <CardText style={{ color: "#ffffff" }}>{a.description}</CardText>
                    <p style={{ color: "#ffffff" }}>
                      <strong>Threshold:</strong> {a.threshold}
                    </p>

                    {/* Barra de progreso si el logro no está desbloqueado */}
                    {!isAchieved && (
                      <>
                        <p style={{ color: "#ffffff" }}>
                          Progreso: {currentValue}/{threshold}
                        </p>
                        <Progress className="custom-progress" value={progressPercent}>
                          {Math.round(progressPercent)}%
                        </Progress>
                      </>
                    )}

                    {isAdmin && (
                      <div className="d-flex justify-content-around mt-3">
                        <Button color="warning" tag={Link} to={`/achievements/${a.id}`}>
                          <i className="fas fa-pencil-alt"></i>
                        </Button>
                        <Button
                          color="danger"
                          onClick={() =>
                            deleteFromList(
                              `/api/v1/achievements/${a.id}`,
                              a.id,
                              [achievements, setAchievements],
                              [alerts, setAlerts],
                              setMessage,
                              setVisible
                            )
                          }
                        >
                          <i className="fas fa-trash-alt"></i>
                        </Button>
                      </div>
                    )}
                  </CardBody>
                </Card>
              </Col>
            );
          })}
        </Row>
      </div>
      {isAdmin && (
        <div className="text-center mt-4">
          <Button color="success" tag={Link} to={`/achievements/new`}>
            <i className="fas fa-plus"></i> Create Achievement
          </Button>
        </div>
      )}
    </div>
  );
}
