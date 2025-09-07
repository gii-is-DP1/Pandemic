import { useEffect } from "react";
import { useParams, Link } from "react-router-dom";
import { Button } from "reactstrap";
import confetti from "canvas-confetti";
import "../static/css/user_info/result.css";

const roles = {
    militar: {
        title: "¡Eres un Militar!",
        description: "¡Estás listo para combatir cualquier amenaza con tu fuerza y valentía!",
        color: "#ff4757",
        image: "https://i.pinimg.com/474x/45/2f/09/452f09ed5182af6d8e3277ab4207f6a3.jpg",
    },
    medico: {
        title: "¡Eres un Médico!",
        description: "Eres el sanador del grupo, salvando vidas con tu conocimiento y botiquín.",
        color: "#2ed573",
        image: "https://th.bing.com/th/id/OIP.IaCARVUEFBGx5A_T-faxVgAAAA?rs=1&pid=ImgDetMain",
    },
    zombie: {
        title: "¡Eres un Zombie!",
        description: "Uh... parece que te uniste al lado oscuro. ¡Auuughhhgghh!",
        color: "#57606f",
        image: "https://th.bing.com/th/id/R.8c6449d413a5cc684a8ea5f22ec97787?rik=TBLYuRTD1CZIsg&pid=ImgRaw&r=0",
    },
    capitan: {
        title: "¡Eres un Capitán!",
        description: "Con liderazgo y estrategia, guías a todos hacia la victoria.",
        color: "#1e90ff",
        image: "https://i.pinimg.com/originals/93/7a/7a/937a7a7713472c8613d7cb5cab44f92b.jpg",
    },
};

export default function PandemicRoleResult() {
    const { role } = useParams();
    const roleData = roles[role];

    useEffect(() => {
        if (roleData) {
            confetti({
                particleCount: 200,
                spread: 100,
                origin: { y: 0.7 },
            });
        }
    }, [roleData]);

    if (!roleData) {
        return <div className="result-error">¡Rol no encontrado!</div>;
    }

    return (
        <div className="role-result-container" style={{ backgroundColor: roleData.color }}>
            <div className="role-card">
                <img src={roleData.image} alt={roleData.title} className="role-image" />
                <h1 className="role-title">{roleData.title}</h1>
                <p className="role-description">{roleData.description}</p>
                <Link to="/game">
                    <Button color="light" className="role-button">
                        Volver pantalla principal
                    </Button>
                </Link>
            </div>
            {/* Elementos decorativos */}
            <div className="decorative-elements">
                <div className="circle circle-1"></div>
                <div className="circle circle-2"></div>
                <div className="triangle"></div>
            </div>
        </div>
    );
}
