import React from "react";
import useCurrentUser from "../util/UseCurrentUser";
// Este componente es un ejemplo de cómo usar el hook useCurrentUser
export default function CurrentUser() {
    const { data, error } = useCurrentUser();

    if (error) {
        return <div>{error}</div>;
    }

    return (
        <div>
            <h1>Current User</h1>
            {data && (data.role === "ADMIN" || data.role ==="PLAYER") && <p>UserRole: {data.role}, UserName: {data.username}</p>}
            {data &&  (data.role !== "ADMIN" && data.role !=="PLAYER") && <p> No user logged in</p>}
        </div>
    );
}
