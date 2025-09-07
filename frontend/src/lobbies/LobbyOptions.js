import {Button} from "reactstrap";
import {useNavigate} from "react-router-dom";
import { useEffect, useState } from "react";
import { Modal, ModalHeader, ModalBody } from "reactstrap";
import tokenService from "../services/token.service";
import "../static/css/lobbies/lobbyOptions.css"
import VideoBackground from "./Background";

const achievementSound = new Audio("/achievement-unlocked.mp3");


export default function LobbyOptions() {
    const navigate = useNavigate();
    const [modalOpen, setModalOpen] = useState(false);
    const [achievementChecked, setAchievementChecked] = useState(false); // Evita múltiples llamadas
    const [user, setUser] = useState({});


    const handleCreationClick= () =>{
        navigate('/lobbies/new')
    };

    const handleLookingForLobbiesClick=() =>{
        navigate('/lobbies')
    };
    const handleLookingForGamesInProcessClick=() =>{
       navigate('/games/InProgress')
    }

    const handleLookingForFinishedGamesClick=() =>{
        navigate('/games/finished')
    }

    const jwt= tokenService.getLocalAccessToken()


    useEffect(() => {
      const fetchAchievements = async () => {
        try {
          const userID = tokenService.getUser().id;

          if (sessionStorage.getItem("achievementShown") === "true") {
              return; // No mostrar el modal si ya se mostró
          }
          const response1 = await fetch(`/api/v1/users/${userID}/user`, {
              headers: { Authorization: `Bearer ${jwt}` },

          });

          if (!response1.ok) {
              throw new Error("Failed to fetch user data");
          }

          const userData = await response1.json();
          console.log("User Data:", userData);

          const response = await fetch(`/api/v1/users/${userID}/achievements`, {
            headers: { Authorization: `Bearer ${jwt}` },
          });

          const achievements = await response.json();


          const bienv=achievements.find((a) => a.name.toLowerCase() === "bienvenido");
          if (bienv && userData.loginCount === 1) {
            setModalOpen(true);
            achievementSound.play();
            sessionStorage.setItem("achievementShown", "true");
          }
        } catch (error) {
          console.error("Error fetching achievements:", error);
        } finally {
          setAchievementChecked(true);
        }
      };
      if (jwt && !achievementChecked){
        fetchAchievements();
      }

    }, [jwt, achievementChecked]);
    useEffect(() => {
        const fetchUser = async () => {
            const userId = tokenService.getUser().id;
            const response = await fetch(`/api/v1/users/${userId}`, {
                headers: { Authorization: `Bearer ${jwt}` },
            });
            const data = await response.json();
            setUser(data);
        };
        fetchUser();
    }, [ jwt]);


    return(
        <div className="lobby-options-container">
            <VideoBackground />
            <div className="lobby-options-content">
                <img src={"/pandemicOriginal.png"} alt={"pandemic"}/>
                {jwt && user.authority==="PLAYER" &&
                <div className="lobby-options-buttons">
                    <Button onClick={handleCreationClick}>Create lobby</Button>
                    <Button onClick={handleLookingForLobbiesClick}>Explore</Button>
                    <Button onClick={handleLookingForGamesInProcessClick}>Friends Games</Button>

                </div>
                }
                {jwt && user.authority==="ADMIN" &&
                    <div className="lobby-options-buttons">
                        <Button onClick={handleLookingForFinishedGamesClick}>Finished Games</Button>
                        <Button onClick={handleLookingForGamesInProcessClick}>In Progress Games</Button>
                    </div>
                }
            </div>
            <Modal isOpen={modalOpen} toggle={() => setModalOpen(false)}>
                <ModalHeader toggle={() => setModalOpen(false)}>Achievement Unlocked!</ModalHeader>
                <ModalBody>
                    <p>Thank you for joining us! We hope you enjoy the game!</p>
                     <img
                        src="https://cdn-icons-png.flaticon.com/512/847/847969.png"
                        alt="Bienvenido"
                        style={{ width: "100px", display: "block", margin: "0 auto" }}
                      />
                </ModalBody>
            </Modal>
        </div>
    );
}
