import React, {useEffect} from 'react';
import '../static/css/App.css';
import '../static/css/home/home.css';
import { useNavigate } from "react-router-dom";
import tokenService from "../services/token.service";

export default function Home() {
    const jwt = tokenService.getLocalAccessToken();

    const navigate = useNavigate();
    useEffect(() => {
        if (jwt) {
            navigate('/game');
        } else {
            navigate('/login');
        }
    }, [jwt, navigate]);
}
