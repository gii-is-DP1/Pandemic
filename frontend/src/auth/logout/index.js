import React from "react";
import "../../static/css/auth/authButton.css";
import "../../static/css/auth/authPage.css";
import tokenService from "../../services/token.service";
import backgroundImage from '../../static/images/PandemicFondoHome.gif';
import { useNavigate } from "react-router-dom";

const Logout = () => {
    async function sendLogoutRequest() {
        const user = tokenService.getUser();
        const jwt = tokenService.getLocalAccessToken();
        //const navigate = useNavigate();
        if (user) {
            await fetch(`/api/v1/auth/logout/${user.id}`, {
                method: 'POST',
                headers: {
                    Authorization: `Bearer ${jwt}`,
                    Accept: 'application/json',
                    'Content-Type': 'application/json',
                },
            })
                .then((response) => {
                    if (response.status === 200) {
                        tokenService.removeUser();
                        sessionStorage.removeItem("achievementShown");
                        window.location.href = "/";
                    } else {
                        return Promise.reject("Logout failed");
                    }
                })
                .catch((error) => {
                    alert(error);
                });
        } else {
            alert("There is no user logged in");
        }
    }

    return (
        <div className="auth-page-container home-page-container">
            {/* Imagen de fondo */}
            <img src={backgroundImage} alt="Background" className="home-background-image"/>

            {/* Contenido principal */}
            <div className="home-hero-div logout-container">
                <div className="home-border-line"></div>
                <div className="home-button-container">
                    <div className="auth-form-container">
                        <h2 className="text-center text-md">
                            Are you sure you want to log out? If you are in a lobby or a game you will be expelled from
                            it.
                        </h2>
                        <div className="options-row">
                            <a href="/" className={"cancel-link"}>NO</a>
                            <button className="auth-button" onClick={() => sendLogoutRequest()}>
                                Yes
                            </button>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default Logout;
