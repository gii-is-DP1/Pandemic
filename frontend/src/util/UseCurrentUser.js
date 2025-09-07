import { useState, useEffect } from "react";
import axios from "axios";
import tokenService from "../services/token.service";
// Este hook se encarga de obtener el rol del usuario actual
export default function useCurrentUser() {
    const [data, setData] = useState(null);
    const [error, setError] = useState(null);
    const jwt = tokenService.getLocalAccessToken();

    useEffect(() => {
        const fetchData = async () => {
            try {
                const response = await axios.get("/api/v1/currentUser/role", {
                    headers: {
                        Authorization: `Bearer ${jwt}`
                    }
                });
                setData(response.data);
            } catch (error) {
                setError("Error fetching data");
            }
        };

        fetchData();
    }, [jwt]);

    return {data, error};
}
