import React, { useState, useEffect, useRef } from 'react';
import { Navbar, NavbarBrand, NavLink, NavItem, Nav, NavbarToggler, Collapse } from 'reactstrap';
import { Link, useNavigate } from 'react-router-dom';
import tokenService from './services/token.service';
import jwt_decode from "jwt-decode";
import './static/css/AppNavbar.css';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';
import {
    faEnvelope,
    faUsers,
    faTrophy,
    faBiohazard,
    faAddressCard,
    faChartLine,
    faMedal,
    faBook,
    faVirus,
    faCog,
    faVolumeMute,
    faVolumeUp
} from '@fortawesome/free-solid-svg-icons';
import axios from 'axios';
function AppNavbar() {
    const [roles, setRoles] = useState([]);
    const jwt = tokenService.getLocalAccessToken();
    const [collapsed, setCollapsed] = useState(true);
    const [hasNotifications, setHasNotifications] = useState(false);
    const [currentGame, setCurrentGame] = useState(null);
    const [isMusicMuted, setIsMusicMuted] = useState(false);
    const [showSettings, setShowSettings] = useState(false);
    const audioRef = useRef(null);
    const navigation = useNavigate();
    const currentUser = tokenService.getUser();

    const toggleNavbar = () => setCollapsed(!collapsed);
    const toggleSettings = () => setShowSettings(!showSettings);
    const [userInteracted, setUserInteracted] = useState(false); // Para saber si el usuario interactua



    useEffect(() => {
        if (jwt) {
            const decodedToken = jwt_decode(jwt);
            setRoles(decodedToken.authorities);
            checkNotifications();
            checkCurrentGame()
        }
    }, [jwt]);

    useEffect(() => {
        const pollUserStatus = async () => {
            try {
                const response = await fetch(`/api/v1/users/${currentUser.id}`);
                if (response.status === 404) {
                    tokenService.removeUser();
                    navigation('/');
                }
            } catch (error) {
                if (error.response && error.response.status === 404) {
                    tokenService.removeUser();
                    navigation('/');
                }
            }
        };

        const intervalId = setInterval(pollUserStatus, 5000);

        return () => clearInterval(intervalId);
    }, [currentUser]);

    useEffect(() => {
        let timer;
        if (userInteracted && audioRef.current && !currentGame) {
            timer = setTimeout(() => {
                if (!isMusicMuted) {
                    audioRef.current.loop = true;
                    audioRef.current.play().catch((error) => {
                        console.error('Error playing audio:', error);
                    });
                }
            }, 500); // Retraso de 3 segundos
        }
        if (currentGame && currentGame.getStatus == "IN_PROGRESS" && audioRef.current) {
            audioRef.current.pause();
        }
        return () => clearTimeout(timer);
    }, [userInteracted, currentGame, isMusicMuted]);


    const toggleMusic = () => {
        setIsMusicMuted(!isMusicMuted);
        if (isMusicMuted) {
            audioRef.current.play();
        } else {
            audioRef.current.pause();
        }
    };

    const checkNotifications = async () => {
        try {
            const userId = tokenService.getUser().id;
            const token = tokenService.getLocalAccessToken();

            const [friendRes, inviteRes] = await Promise.all([
                axios.get(`/api/v1/friend-requests/received/${userId}`, {
                    headers: { Authorization: `Bearer ${token}` },
                }),
                axios.get(`/api/v1/users/${userId}/invitations`, {
                    headers: { Authorization: `Bearer ${token}` },
                }),
            ]);

            const hasFriendRequests = friendRes.data.length > 0;
            const hasInvitations = inviteRes.data.length > 0;

            setHasNotifications(hasFriendRequests || hasInvitations);
        } catch (error) {
            console.error('Error checking notifications:', error);
        }
    };


    const checkCurrentGame = async () => {
        try {
            const username = tokenService.getUser().username;
            const token = tokenService.getLocalAccessToken();

            const [game] = await Promise.all([
                axios.get(`/api/v1/games/current-game/${username}`, {
                    headers: { Authorization: `Bearer ${token}` },
                }),
            ]);

            if (game) setCurrentGame(game.data);
            else setCurrentGame(null);
        } catch (error) {
            if (error.response && error.response.status === 404) {
                // No loguear el error porque es esperado
            } else {
                console.error('Error checking game status:', error);
            }
            setCurrentGame(null);
        }
    };


    useEffect(() => {
        const interval = setInterval(() => {
            if (jwt) {
                checkNotifications();
                checkCurrentGame()
            }
        }, 6000);
        return () => clearInterval(interval);
    }, [jwt]);

    let adminLinks = <></>;
    let ownerLinks = <></>;
    let userLinks = <></>;
    let userLogout = <></>;
    let publicLinks = <></>;
    if(tokenService && tokenService.getUser() && tokenService.getUser().id !== null) {
        roles.forEach((role) => {
            if (role === "ADMIN") {
                adminLinks = (
                    <>
                        <NavItem>
                            <NavLink className="nav-link" tag={Link} to="/users"><FontAwesomeIcon icon={faUsers} /></NavLink>
                        </NavItem>
                        <NavItem>
                            <NavLink className="nav-link" tag={Link} to="/achievements"><FontAwesomeIcon icon={faTrophy}/></NavLink>
                        </NavItem>
                        <NavItem>
                            <NavLink className="nav-link" tag={Link} to="/top-winners"><FontAwesomeIcon icon={faMedal}/></NavLink>
                        </NavItem>
                        <NavItem>
                            <NavLink className="nav-link" tag={Link} to="/rules"><FontAwesomeIcon icon={faBook}/></NavLink>
                        </NavItem>
                    </>
                );
            }

            if (role === "PLAYER") {
                ownerLinks = (
                    <>
                        <NavItem>
                            <NavLink className="nav-link" tag={Link} to="/achievements"><FontAwesomeIcon icon={faTrophy}/></NavLink>
                        </NavItem>
                        <NavItem>
                            <NavLink className="nav-link" tag={Link} to="/friends"><FontAwesomeIcon icon={faUsers} /></NavLink>
                        </NavItem>
                        <NavItem>
                            <NavLink className="nav-link" tag={Link} to="/messages">
                                <FontAwesomeIcon icon={faEnvelope} />
                                <span className={`notification-dot ${hasNotifications ? 'visible' : ''}`}>!</span>
                            </NavLink>
                        </NavItem>
                        <NavItem>
                            <NavLink className="nav-link" tag={Link} to={`/statistics/${tokenService.getUser().id}`}><FontAwesomeIcon icon={faChartLine}/></NavLink>
                        </NavItem>
                        <NavItem>
                            <NavLink className="nav-link" tag={Link} to="/top-winners"><FontAwesomeIcon icon={faMedal}/></NavLink>
                        </NavItem>
                        <NavItem>
                            <NavLink className="nav-link" tag={Link} to="/rules"><FontAwesomeIcon icon={faBook}/></NavLink>
                        </NavItem>
                        <NavItem>
                            {currentGame != null && (
                                <NavLink className="nav-link return-to-game" tag={Link} to={`${currentGame}`}><FontAwesomeIcon icon={faVirus} /></NavLink>
                            )}
                        </NavItem>
                    </>
                );
            }
        });
    }

    if (!jwt) {
        publicLinks = <></>;
    } else {
        userLinks = (
            <>
                <NavItem>
                    <NavLink className="nav-link" tag={Link} to="/game"><FontAwesomeIcon icon={faBiohazard}/></NavLink>
                </NavItem>
                <NavItem>
                    <NavLink className="nav-link" tag={Link} to={`/user/${tokenService.getUser().id}`}><FontAwesomeIcon icon={faAddressCard}/></NavLink>
                </NavItem>
            </>
        );
        userLogout = <></>;
    }

    return (
        <div className="main-container" onClick={()=> setUserInteracted(true)}>
            <audio ref={audioRef} src="/menu-music.mp3" />
            <Navbar expand="md" dark color="dark">
                <NavbarBrand href="/">
                    <img alt="logo" src="/pandemicOriginal.png" style={{ height: 30 }} />
                </NavbarBrand>
                <NavbarToggler onClick={toggleNavbar} className="ms-2" />
                <Collapse isOpen={!collapsed} navbar>
                    <Nav className="me-auto mb-2 mb-lg-0" navbar>
                        {userLinks}
                        {adminLinks}
                        {ownerLinks}
                        {publicLinks}
                        {userLogout}
                    </Nav>
                    <div className="settings-container">
                        <button className="settings-button" onClick={toggleSettings}>
                            <FontAwesomeIcon icon={faCog} />
                        </button>
                        {showSettings && (
                            <div className="settings-menu">
                                <button className="music-toggle-button" onClick={toggleMusic}>
                                    <FontAwesomeIcon icon={isMusicMuted ? faVolumeMute : faVolumeUp} />
                                </button>
                            </div>
                        )}
                    </div>
                </Collapse>
            </Navbar>
        </div>
    );
}

export default AppNavbar;
