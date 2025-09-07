import React, { useState } from "react";
import { Alert } from "reactstrap";
import FormGenerator from "../../components/formGenerator/formGenerator";
import tokenService from "../../services/token.service";
import "../../static/css/auth/authButton.css";
import { loginFormInputs } from "./form/loginFormInputs";
import backgroundImage from '../../static/images/PandemicFondoHome.gif';

export default function Login() {
  const [message, setMessage] = useState(null)
  const loginFormRef = React.createRef();      
  

  async function handleSubmit({ values }) {

    const reqBody = values;
    setMessage(null);
    await fetch("/api/v1/auth/signin", {
      headers: { "Content-Type": "application/json" },
      method: "POST",
      body: JSON.stringify(reqBody),
    })
      .then(function (response) {
        if (response.status === 200) return response.json();
        else return Promise.reject("Invalid login attempt");
      })
      .then(function (data) {
        tokenService.setUser(data);
        tokenService.updateLocalAccessToken(data.token);
        window.location.href = "/game";
      })
      .catch((error) => {         
        setMessage(error);
      });            
  }

  
    return (
        <div className="auth-page-container home-page-container">
            {/* Imagen de fondo */}
            <img src={backgroundImage} alt="Background" className="home-background-image"/>
            {message ? (
                <Alert color="primary">{message}</Alert>
            ) : (
                <></>
            )}
            {/* Contenido principal */}
            <div className="home-hero-div login-container">
                <div className="home-border-line"></div>
                <div className="home-button-container">
                    <h1>Login</h1>

                    <div className="auth-form-container">
                        <FormGenerator
                            ref={loginFormRef}
                            inputs={loginFormInputs}
                            onSubmit={handleSubmit}
                            numberOfColumns={1}
                            listenEnterKey
                            buttonText="Login"
                            buttonClassName="auth-button"
                        />
                    </div>
                    <div className={"register-link"}>
                        <p>Don't have an account yet?</p>
                        <a href={"/register"}>Register here!</a>
                    </div>
                </div>
            </div>
        </div>
    );
}
