import React, { useState } from "react";
import { Link } from "react-router-dom";
import {Alert, Form, Input, Label} from "reactstrap";
import tokenService from "../../services/token.service";
import "../../static/css/admin/adminPage.css";
import getErrorModal from "../../util/getErrorModal";
import getIdFromUrl from "../../util/getIdFromUrl";
import useFetchData from "../../util/useFetchData";
import useFetchState from "../../util/useFetchState";
import backgroundImage from "../../static/images/PandemicFondoHome.gif";
import FormGenerator from "../../components/formGenerator/formGenerator";
import {loginFormInputs} from "../login/form/loginFormInputs";

const jwt = tokenService.getLocalAccessToken();

export default function Register() {
    const emptyItem = {
        id: null,
        username: "",
        password: "",
        authority: null,
    };
    const [message, setMessage] = useState(null);
    const [visible, setVisible] = useState(false);
    const [user, setUser] = useState(emptyItem);
    const auths = useFetchData(`/api/v1/users/authorities`, jwt);
    function handleChange(event) {
        const target = event.target;
        const value = target.value;
        const name = target.name;
        if (name === "authority") {
            const auth = auths.find((a) => a === value)
            setUser({ ...user, authority: auth });
        } else setUser({ ...user, [name]: value });
    }

    function handleSubmit(event) {
        event.preventDefault();

        fetch("/api/v1/users", {
            method: "POST",
            headers: {
                Authorization: `Bearer ${jwt}`,
                Accept: "application/json",
                "Content-Type": "application/json",
            },
            body: JSON.stringify(user),
        })
            .then((response) => response.json())
            .then((json) => {
                if (json.message) {
                    setMessage(json.message);
                    setVisible(true);
                } else {
                    // Realizar signin si la creación del usuario fue exitosa
                    const loginRequest = {
                        username: user.username,
                        password: user.password,
                    };

                    fetch("/api/v1/auth/signin", {
                        method: "POST",
                        headers: {
                            "Content-Type": "application/json",
                        },
                        body: JSON.stringify(loginRequest),
                    })
                        .then((response) => response.json())
                        .then((data) => {
                            tokenService.setUser(data);
                            tokenService.updateLocalAccessToken(data.token);
                            window.location.href = "/game";
                        })
                        .catch((error) => {
                            setMessage(error.message);
                            setVisible(true);
                        });
                }
            })
            .catch((message) => alert(message));
    }

    const modal = getErrorModal(setVisible, visible, message);
    const authOptions = auths.map((auth, index) => (
        <option key={index} value={auth}>
            {auth}
        </option>
    ));

    return (
        <div className="auth-page-container user-input">
            {modal}
            <div className="auth-page-container home-page-container">
                {/* Imagen de fondo */}
                <img src={backgroundImage} alt="Background" className="home-background-image"/>
                {message ? (
                    <Alert color="primary">{message}</Alert>
                ) : (
                    <></>
                )}
                {/* Contenido principal */}
                <div className="home-hero-div register-container">
                    <div className="home-button-container">
                        <h2>Register</h2>

                        <div className="auth-form-container">
                            <Form onSubmit={handleSubmit}>
                                <div className="custom-form-input">
                                    <Label for="username" className="custom-form-input-label">
                                        Username
                                    </Label>
                                    <Input
                                        type="text"
                                        required
                                        name="username"
                                        id="username"
                                        value={user.username || ""}
                                        onChange={handleChange}
                                        className="custom-input"
                                    />
                                </div>
                                <div className="custom-form-input">
                                    <Label for="lastName" className="custom-form-input-label">
                                        Password
                                    </Label>
                                    <Input
                                        type="password"
                                        required
                                        name="password"
                                        id="password"
                                        value={user.password || ""}
                                        onChange={handleChange}
                                        className="custom-input"
                                    />
                                </div>
                                <Label for="authority" className="custom-form-input-label">
                                    Authority
                                </Label>
                                <div className="custom-form-input">
                                    <Input
                                        type="select"
                                        required
                                        name="authority"
                                        id="authority"
                                        value={user.authority || ""}
                                        onChange={handleChange}
                                        className="custom-input"
                                    >
                                        <option value="">None</option>
                                        {authOptions}
                                    </Input>
                                </div>
                                <div className="custom-button-row">
                                    <button className="auth-button">Save</button>
                                    <a href="/" className={"cancel-link"}>Cancel</a>
                                </div>
                            </Form>
                        </div>
                        <div className={"login-link"}>
                            <p>Already have an account?</p>
                            <a href={"/login"}>Login here!</a>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
}
