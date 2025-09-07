import React, { useState } from "react";
import {Container, Row, Col, Accordion, AccordionItem, AccordionHeader, AccordionBody} from "reactstrap";

import { FaChevronDown, FaChevronRight } from "react-icons/fa";

import "../static/css/rules/gameRules.css";

export default function GameRules() {
  const [open, setOpen] = useState("");

  const toggle = (id) => {
    setOpen(open === id ? "" : id);
  };

  const rulesData = [
    {
      id: "1",
      title: "Game Overview",
      content: `
        <p>
          In "Pandemic: Hot Zone - North America," players collaborate as a team
          of specialists to treat diseases, share knowledge, and discover cures
          for three diseases threatening North America. The game ends when you
          either discover the vaccines for the three diseases, the outbreak
          level reaches level 4, one of the diseases has no more cubes to place,
          or the player deck is empty.
        </p>
      `,
    },
    {
      id: "2",
      title: "Difficulty Levels",
      content: `
        <ul>
          <li><strong>Beginner:</strong> It has no crisis cards, it is thought for new players and to
          play it just one time.</li>
          <li><strong>Standard:</strong> A balanced experience for most players, in which three crisis
          cards are added to the player deck.</li>
          <li><strong>Heroic:</strong> Maximum crisis cards are added to the player deck for an
          intense challenge.</li>
        </ul>
      `,
    },
    {
      id: "3",
      title: "Characters and Abilities",
      content: `
        <ul>
          <li><strong>Medic:</strong> Can remove all cubes of one color when treating a disease. Once
            a cure for a disease is discovered, the Medic can remove all cubes of that color from a
            city for free.</li>
          <li><strong>Dispatcher:</strong> Can move any pawn to any city with another pawn. Can also
            move other players' pawns to neighboring cities as if they were their own.</li>
          <li><strong>Researcher:</strong> Can give any city card to another player in the same city.</li>
          <li><strong>Generalist:</strong> Can do 5 actions per turn instead of 4.</li>
        </ul>
      `,
    },
    {
      id: "4",
      title: "Game Phases",
      content: `
        <ul>
          <li>
            <strong>Player Actions Phase:</strong> Players take turns performing 4 actions.
            Actions include moving between cities, with three types of movements:
            a neighbouring city, a direct flight (if you have the card of that city),
            and a charter flight (you can pick the destination city if you have the card of the city
            you are in). Also, treating diseases, exchanging cards and discovering vaccines
            (you need four city cards of the same colour). All actions cost 1 action.
            When a player has no more actions, the player deck phase starts.
          </li>
          <li>
            <strong>Player Deck Phase:</strong> Draw 2 cards from the player deck. If an epidemic
            or crisis card is drawn, resolve it. If the epidemic and crisis cards are in that
            order, resolve the crisis card first. When both cards are drawn and/or resolved,
            the infection deck phase starts.
          </li>
          <li>
            <strong>Infection Deck Phase:</strong> Draw a number of infection cards equal to the
            infection rate and place one cube of the matching color in each city drawn.
            When a city has 3 cubes of any color, an outbreak occurs. Increase the outbreak level,
            and place a cube of the same color in all connected cities.
            When all the infection cards are drawn, another player starts its turn.
          </li>
        </ul>
      `,
    },
    {
      id: "5",
      title: "The Game",
      content: `
        <p>
          The game can be played from 2 to 4 players. The initial cards are 3 per player
          if there are 2 players, and 2 per player if there are 3 or 4 players.
          The initial cubes are 3 for the 2nd first infection cards drawn, 2 for the 3rd
          and 4th, and 1 for the 5th and 6th. The initial outbreak level is 0.
          The initial infection rate is 1, in which 2 infection cards are drawn.
        </p>
        <p>
          The order of the players is determined by the city card with the maximum population
          in their hand. All cards when played or resolved are placed in the discard pile
          of the corresponding deck.
        </p>
      `,
    },
    {
      id: "6",
      title: "Type of Cards",
      content: `
        <ul>
          <li>
            <strong>City:</strong> Represented by a card with the name of the city and the color of
            the city. It is drawn in the player deck phase and is used to move between cities and
            to treat diseases. It costs one action to use them. There are as many city cards as
            cities.
          </li>
          <li>
            <strong>Event:</strong> Represented by a card with a special ability. It is drawn in
            the player deck. Some can be played at any time, others in a specific stage of the turn,
            and it costs no actions to use them. There are four types of events:
            <ul>
              <li><strong>Airlift:</strong> Move 1 pawn to any city.</li>
              <li><strong>Borrowed Time:</strong> The current player can do 2 additional actions
                this turn.</li>
              <li><strong>One Quiet Night:</strong> Skip the Draw Infection Cards Step this turn
                or resolve just one if the crisis Logistics Failure is active.</li>
              <li><strong>Remote Treatment:</strong> Return any two cubes from the board to the
                supply.</li>
            </ul>
          </li>
          <li>
            <strong>Crisis:</strong> Represented by a card with a negative effect. It is drawn in
            the player deck phase and it can't be kept; the effect may be temporary or instant.
            There are 6 crisis cards:
            <ul>
              <li><strong>Contamination:</strong> Choose 1 pawn and the color of its city, then
                place one cube of that color in each connected city.</li>
              <li><strong>Hot Spot:</strong> Draw the bottom card from the infection deck and
                place 3 matching cubes of that city.</li>
              <li><strong>Limited Options:</strong> Reduce players' cards to 5 cards. Discard or
                play events as needed. When the next crisis card is drawn, discard this one.</li>
              <li><strong>Logistics Failure:</strong> Resolve the draw infection cards step twice
                in this turn. If the One Quiet Night event is played, resolve the step once
                instead.</li>
              <li><strong>Planes Grounded:</strong> Players cannot do the Direct Flight or Charter
                Flight. When the next crisis card is drawn, discard this one.</li>
              <li><strong>Sanitation Failure:</strong> Advance the infection Rate Marker, unless
                it is already at the end of the track.</li>
            </ul>
          </li>
          <li>
            <strong>Epidemic:</strong> Represented by a card with three phases. It is drawn in the
            player deck phase and what it does is to increase the infection level, infect the city
            at the bottom of the infection deck with three matching cubes, and shuffle the infection
            discard pile, placing some of them at the top of the infection deck. There are 3
            epidemic cards. They are immediately resolved when drawn.
          </li>
          <li>
            <strong>Infection:</strong> Represented like a city card but with the virus. It is drawn
            in the infection deck and when revealed place one matching cube in that city.
          </li>
        </ul>
      `,
    },
  ];

  return (
    <div className="gamerules-div">
      <Row>
        <Col>
          <h1 className="gamerules-title">Pandemic: Hot Zone - North America Rules</h1>
        </Col>
      </Row>

      <Accordion open={open} toggle={toggle}>
        {rulesData.map((item) => (
          <AccordionItem key={item.id} className="rule-accordion-item">
            <AccordionHeader targetId={item.id}>
              <span
                className={`accordion-icon ${
                  open === item.id ? "icon-rotate" : ""
                }`}
              >
                {open === item.id ? <FaChevronDown /> : <FaChevronRight />}
              </span>
              <span className="accordion-title">{item.title}</span>
            </AccordionHeader>
            <AccordionBody accordionId={item.id}>
              <div
                dangerouslySetInnerHTML={{
                  __html: item.content,
                }}
              />
            </AccordionBody>
          </AccordionItem>
        ))}
      </Accordion>
    </div>
  );
}
