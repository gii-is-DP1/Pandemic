import React from "react";

export default function renderBoardContainer(currentUser, infection, outbreak, red_vaccine, yellow_vaccine, blue_vaccine,
                                             citiesNP, animatingCards, playableCardsDiscarded, infectionCardsDiscarded,
                                             cardToShow, turnStage, actualPlayerTurn, infectionCardToShow, waitingForDestination,
                                             players, infectionCards, playableCards) {
    const cities = citiesNP.map(city => ({
        ...city,
        nombreOriginal: city.name,
        name: city.name
            .trim()
            .replace(/\s+/g, '') // Eliminar espacios
            .toLowerCase(),// Convertir a minúsculas
        color: assignCityColor(city.name.trim()
            .replace(/\s+/g, '') // Eliminar espacios
            .toLowerCase())
    }));

    // render html
    return (
        <div className="board-container">
            <img src={'/Tablero.png'} alt="Game Board" className="game-board"/>

            <div id="cities">
                {cities.map(city => (
                    <div key={city.id} id={city.name} className="city">
                        <button
                            id={`${city.name}-btn`}
                            className={`cityButton ${city.color}`}
                            onClick={() => {
                                if (waitingForDestination) {
                                    handleSelectDestination(city.nombreOriginal);
                                } else {
                                    handleMoveCityNeighbor(city.nombreOriginal);
                                }
                            }} // Llamada a la función moverse a vecino cuando se pulse el botón
                        ></button>

                        {/* Renderizamos los virus directamente */}
                        <div id={`${city.name.toLowerCase()}-viruses`} className="city-viruses">
                            {city.cityViruses.map(virus => (
                                [...Array(virus.quantity)].map((_, i) => {
                                    let virusId;
                                    switch (virus.colour) {
                                        case 'RED':
                                            virusId = 'virus-red';
                                            break;
                                        case 'BLUE':
                                            virusId = 'virus-blue';
                                            break;
                                        case 'YELLOW':
                                            virusId = 'virus-yellow';
                                            break;
                                        default:
                                            virusId = 'virus-unknown';
                                    }
                                    return <button key={i} className='virus-unit' id={virusId}
                                                   onClick={() => {
                                                       if (!waitingForDestination) {
                                                           handleRemoveVirus(virus.virusId, city.nombreOriginal);
                                                       }
                                                   }}></button>
                                })
                            ))}
                        </div>

                        {players
                            .filter(player => player.cityName.trim()
                                .replace(/\s+/g, '') // Elimina espacios
                                .toLowerCase() === city.name)
                            .map(player => (
                                <div
                                    key={player.id}
                                    className={`pawn ${pawnTypes[player.name.toLowerCase()]}`}
                                    style={{
                                        backgroundImage: `url('/${pawnColors[player.name.toLowerCase()] || 'PeonGris.png'}')`
                                    }}
                                ></div>
                            ))}
                    </div>
                ))}
            </div>

            {getInfection(infection)}
            {getOutbreak(outbreak)}
            {getVaccines(red_vaccine, yellow_vaccine, blue_vaccine)}

            {infectionCardsDiscarded.length > 0 && (
                <div className="discarded-infection-card">
                    <img src="/resources/images/cards/Back_infection.png" alt="Discarded Infection Card"/>
                </div>)}
            <div className="infection-cards">
                <img src="/resources/images/cards/Infection_deck.png" alt="Infection Card"/>
                {infectionCards.length > 0 && turnStage === "INFECTION_DECK" && actualPlayerTurn && actualPlayerTurn.userId === currentUser.id && infectionCardToShow === null && (
                    <button className="infection-cards-button" onClick={handleStealInfectionCard}></button>
                )}
            </div>

            {playableCardsDiscarded.length > 0 && (
                <div className="discarded-player-card">
                    <img src="/resources/images/cards/Back_player.png" alt="Discarded Player Card"/>
                </div>)}
            <div className="playable-cards">
                <img src="/resources/images/cards/Player_deck.png" alt="Player Card"/>
                {playableCards.length > 0 && turnStage === "PLAYER_DECK" && actualPlayerTurn && actualPlayerTurn.userId === currentUser.id && cardToShow === null && (
                    <button className="playable-cards-button" onClick={handleStealPlayerDeckCard}></button>
                )}
            </div>

            {cardToShow && (
                <div className="card-to-show">
                    <img src={cardToShow.image} alt={cardToShow.name} className="card-image"/>
                </div>
            )}
            {infectionCardToShow && (
                <div className="card-to-show">
                    <img src={infectionCardToShow.image} alt={infectionCardToShow.name} className="card-image"/>
                </div>
            )}

            <div className="players-info">
                {players.map(player => (
                    <div key={player.id}>
                        {player.userId === currentUser.id &&
                            <div className={`cards-container ${animatingCards ? 'animating' : ''}`}>
                                {player.cards.map((card, index) => (
                                    <div
                                        key={card.id}
                                        style={{
                                            animationDelay: `${index * 0.3}s`, // Retraso escalonado
                                        }}
                                        className={`card ${animatingCards ? 'card-dealing-animation' : ''}`} // Nueva clase para animación de reparto
                                    >
                                        <button onClick={() => handleCardClick(card)} className="card-button">
                                            <img src={card.image} alt={card.name} className="card-image"/>
                                        </button>
                                    </div>
                                ))}
                            </div>}
                    </div>
                ))}
            </div>
        </div>
    );
}

//Lista de ciudades y su color para la carga en el html
const cityColors = {
    seattle: 'red',
    calgary: 'red',
    minneapolis: 'red',
    sanfrancisco: 'red',
    denver: 'red',
    losangeles: 'red',
    phoenix: 'red',
    dallas: 'red',
    indianapolis: 'blue',
    toronto: 'blue',
    montreal: 'blue',
    boston: 'blue',
    newyork: 'blue',
    washington: 'blue',
    atlanta: 'blue',
    chicago: 'blue',
    monterrey: 'yellow',
    guadalajara: 'yellow',
    mexicocity: 'yellow',
    havana: 'yellow',
    miami: 'yellow',
    tegucigalpa: 'yellow',
    santodomingo: 'yellow',
    neworleans: 'yellow',
};
const assignCityColor = cityName => cityColors[cityName.toLowerCase()] || 'gray';
//Lista de ciudades con el nombre parseado y el color asignado


//Constantes colores peones
const pawnColors = {
    'medic': 'PeonNaranja.png',
    'dispatcher': 'PeonRosa.png',
    'researcher': 'PeonMarron.png',
    'generalist': 'PeonGris.png'
};
const pawnTypes = {
    'medic': 'orange',
    'dispatcher': 'pink',
    'researcher': 'brown',
    'generalist': 'grey' // Peón Gris
};

function getInfection(infection) {
    return (
        <div id="infectionIndexes">
            {[...Array(4)].map((_, index) => (
                <div key={`infection${index + 1}`} id={`infection${index + 1}`} className="infection" style={
                    index + 1 === infection ? {} : {display: 'none'}
                }></div>
            ))}
        </div>
    )
}
function getOutbreak(outbreak) {
    return (
        <div id="outbreakIndexes">
            {[...Array(5)].map((_, index) => (
                <div key={`outbreak${index}`} id={`outbreak${index}`} className="outbreak" style={
                    index === outbreak ? {} : {display: 'none'}
                }></div>
            ))}
        </div>
    )
}
function getVaccines(red, yellow, blue) {
    return (
        <div id='vaccines'>
            <div key='Red' id='vaccineRed' className="vaccine" style={red ? {} : {display: 'none'}}></div>
            <div key='Yellow' id='vaccineYellow' className="vaccine" style={yellow ? {} : {display: 'none'}}></div>
            <div key='Blue' id='vaccineBlue' className="vaccine" style={blue ? {} : {display: 'none'}}></div>
        </div>
    )
}
