import React, { useState } from "react";
import { FontAwesomeIcon } from "@fortawesome/react-fontawesome";
import { faCheck, faTimes } from "@fortawesome/free-solid-svg-icons";
import '../static/css/ExchangeModal.css'; // Archivo CSS para estilos personalizados
import confetti from "canvas-confetti";

export default function ExchangeModal({
  isVisible,
  sender,
  card,
  handleAcceptTrade,
  handleRejectTrade,
  onClose,
}) {

  const [modalClass, setModalClass] = useState("");

  if (!isVisible) return null;

  const onAccept = () => {
      setModalClass("accept-mode");
      launchConfetti();
      setTimeout(() => {
        handleAcceptTrade();
        closeModal();
      }, 2000); // Tiempo antes de cerrar modal
    };

    const onReject = () => {
      setModalClass("reject-mode");
      setTimeout(() => {
        handleRejectTrade();
        closeModal();
      }, 2000); // Tiempo antes de cerrar modal
    };

    const closeModal = () => {
        setModalClass("");
        onClose(); // Llama a la función de cierre
      };

    const launchConfetti = () => {
        const modal = document.querySelector(".exchange-modal");
        const { top, left, width, height } = modal.getBoundingClientRect();
        const centerX = left + width / 2;
        const centerY = top + height / 2;

        confetti({
          particleCount: 150,
          startVelocity: 50,
          spread: 90,
          origin: {
            x: centerX / window.innerWidth,
            y: centerY / window.innerHeight,
          },
          colors: ["#4caf50", "#ffeb3b", "#2196f3"],
        });
      };

  return (
  <div className={`modal-overlay ${modalClass}`}>
      <div className={`exchange-modal ${modalClass}`}>
          <h2>Trade Request</h2>
          <p><strong>{sender.name}</strong> wants to exchange the following card:</p>

          <div className="card-preview">
              <img src={card ? card.image : null} alt={card ? card.name : ""} className="card-image" />
              <div className="card-info">
                  <p><strong>Name:</strong> {card ? card.name : ""}</p>
                  <p><strong>Type:</strong> {card ? card.colour : ""}</p>
              </div>
          </div>

          <div className="modal-actions">
              <button className="accept-button" onClick={onAccept}>
                  <FontAwesomeIcon icon={faCheck} /> Accept
              </button>
              <button className="reject-button" onClick={onReject}>
                  <FontAwesomeIcon icon={faTimes} /> Reject
              </button>
          </div>
      </div>
  </div>
);
}
