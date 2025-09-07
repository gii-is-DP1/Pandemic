import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { Button, Progress } from "reactstrap";
import "../static/css/user_info/quiz.css";

export default function PandemicRoleQuiz() {
    const [answers, setAnswers] = useState({});
    const [currentQuestion, setCurrentQuestion] = useState(0);
    const navigate = useNavigate();

    const questions = [
        {
            id: "q1",
            text: "¿Qué harías si un grupo de infectados está cerca?",
            options: ["Combatirlos", "Buscar una cura", "Unirme a ellos", "Guiar a otros"]
        },
        {
            id: "q2",
            text: "¿Cuál es tu herramienta favorita en una crisis?",
            options: ["Arma de fuego", "Botiquín", "Nada, ¡soy un zombie!", "Brújula y mapa"]
        },
        {
            id: "q3",
            text: "¿Qué papel prefieres en un equipo?",
            options: ["Guerrero", "Sanador", "El caos total", "Líder"]
        },
        {
            id: "q4",
            text: "¿Cómo reaccionas bajo presión?",
            options: ["Ataco con todo", "Mantengo la calma y analizo", "Pierdo el control", "Organizo a todos"]
        },
    ];

    const handleAnswer = (option) => {
        setAnswers({ ...answers, [questions[currentQuestion].id]: option });
        if (currentQuestion < questions.length - 1) {
            setCurrentQuestion(currentQuestion + 1);
        } else {
            handleSubmit();
        }
    };

    const handleSubmit = () => {
        const scores = { militar: 0, medico: 0, zombie: 0, capitan: 0 };

        // Evaluar respuestas
        Object.values(answers).forEach((answer) => {
            if (answer === "Combatirlos" || answer === "Arma de fuego" || answer === "Guerrero") scores.militar++;
            if (answer === "Buscar una cura" || answer === "Botiquín" || answer === "Sanador") scores.medico++;
            if (answer === "Unirme a ellos" || answer === "Nada, ¡soy un zombie!" || answer === "El caos total") scores.zombie++;
            if (answer === "Guiar a otros" || answer === "Brújula y mapa" || answer === "Líder" || answer === "Organizo a todos") scores.capitan++;
        });

        const finalRole = Object.keys(scores).reduce((a, b) => (scores[a] > scores[b] ? a : b));
        navigate(`/pandemic-role-result/${finalRole}`);
    };

    return (
        <div className="quiz-container">
            <div className="quiz-header">
                <h1>Descubre tu rol en la pandemia</h1>
                <Progress value={(currentQuestion + 1) / questions.length * 100} />
            </div>
            <div className="quiz-question">
                <h2>{questions[currentQuestion].text}</h2>
                <div className="quiz-options">
                    {questions[currentQuestion].options.map((option, index) => (
                        <Button
                            key={index}
                            color="primary"
                            className="quiz-option-button"
                            onClick={() => handleAnswer(option)}
                        >
                            {option}
                        </Button>
                    ))}
                </div>
            </div>
        </div>
    );
}
