import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Button, Form, FormGroup, Label, Input } from 'reactstrap';
import tokenService from '../services/token.service';
import "../static/css/lobbies/lobbyCreation.css";
import "../static/css/lobbies/lobbyGeneral.css";
import backgroundImage from "../static/images/PandemicFondoHome.gif";

const jwt = tokenService.getLocalAccessToken();

export default function LobbyCreation() {
    const [lobbyName, setLobbyName] = useState('');
    const [isPrivate, setIsPrivate] = useState(false);
    const [difficulty, setDifficulty] = useState('BEGINNER');
    const [message, setMessage] = useState(null);
    const [visible, setVisible] = useState(false);
    const navigate = useNavigate();

    const handleSubmit = async (event) => {
        event.preventDefault();

        await fetch('/api/v1/games/lobbies/new', {
            method: 'POST',
            headers: {
                Authorization: `Bearer ${jwt}`,
                Accept: 'application/json',
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({ name: lobbyName, isPrivate, difficulty }),
        })
            .then((response) => response.json())
            .then((data) => {
                if (data.id) {
                    navigate(`/lobbies/${data.id}`);
                } else {
                    setMessage(data.message);
                    setVisible(true);
                }
            })
            .catch((error) => {
                setMessage(error.message);
                setVisible(true);
            });
    };

    const handleChange = (event) => {
        setLobbyName(event.target.value);
    };

    const handleIsPrivateChange = (event) => {
        setIsPrivate(event.target.checked);
    };

    const handleDifficultyChange = (event) => {
        setDifficulty(event.target.value);
    };

    return (
        <div className="lobby-bg-photo">
            <img src={backgroundImage} alt="Background" className="home-background-image"/>

            <div className="lobby-bg-color">
                <div className="auth-page-container lobby-creation-content">
                    <h2 className="text-center lgs">Create Lobby</h2>
                    <div className="auth-form-container">
                        {visible && <div className="alert alert-danger">{message}</div>}
                        <Form onSubmit={handleSubmit}>
                            <FormGroup>
                                <Label for="lobbyName" className="lgs">Lobby Name</Label>
                                <Input
                                    type="text"
                                    name="lobbyName"
                                    id="lobbyName"
                                    value={lobbyName}
                                    onChange={handleChange}
                                    required
                                />
                            </FormGroup>
                            <FormGroup>
                                <Label for="isPrivate" className="lgs">Is it going to be private?</Label>
                                <Input
                                    type="checkbox"
                                    name="isPrivate"
                                    id="isPrivate"
                                    checked={isPrivate}
                                    onChange={handleIsPrivateChange}
                                />
                            </FormGroup>
                            <FormGroup>
                                <Label for="difficulty" className="lgs">Difficulty</Label>
                                <Input
                                    type="select"
                                    name="difficulty"
                                    id="difficulty"
                                    value={difficulty}
                                    onChange={handleDifficultyChange}
                                >
                                    <option value="BEGINNER">BEGINNER</option>
                                    <option value="STANDARD">STANDARD</option>
                                    <option value="HEROIC">HEROIC</option>
                                </Input>
                            </FormGroup>
                            <div className="button-container"><Button type="submit" color="primary"
                                                                      className="text-center lgs">Create</Button></div>
                        </Form>
                    </div>
                </div>
            </div>
        </div>
    );
}
