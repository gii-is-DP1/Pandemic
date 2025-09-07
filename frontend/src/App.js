import React, {useEffect} from "react";
import { Route, Routes } from "react-router-dom";
import jwt_decode from "jwt-decode";
import { ErrorBoundary } from "react-error-boundary";
import AppNavbar from "./AppNavbar";
import Home from "./home";
import PrivateRoute from "./privateRoute";
import Register from "./auth/register";
import Login from "./auth/login";
import Logout from "./auth/logout";
import tokenService from "./services/token.service";
import UserListAdmin from "./admin/users/UserListAdmin";
import UserEditAdmin from "./admin/users/UserEditAdmin";
import AchievementList from "./achievements/achievementList";
import AchievementEdit from "./achievements/achievementEdit";
import DevelopersList from "./developers/DevelopersList";
import '@fortawesome/fontawesome-free/css/all.min.css';
import CurrentUser from "./home/currentUser";
import { useNavigate } from "react-router-dom";
import { Button } from "reactstrap";
import LobbyOptions from "./lobbies/LobbyOptions";
import LobbyListing from "./lobbies/LobbyListing";
import Lobby from "./lobbies/Lobby";
import LobbyCreation from "./lobbies/LobbyCreation";
import GameMatch from "./games/GameMatch"; // Importa el nuevo componente
import FriendsListing from "./friends/FriendsListing";
import Messages from "./friends/Messages";
import UserInfo from "./user/UserInfo";
import UserRolePandemic from "./user/UserRolePandemic";
import ResultRole from "./user/ResultRole";
import FinishedGamesAdmin from "./admin/users/FinishedGamesAdmin";
import InProgressGamesAdmin from "./admin/users/InProgressGamesAdmin";
import StatisticsList from "./achievements/statisticList";
import TopWinners from "./achievements/topWinners";
import GameRules from "./rules/gameRules";
function ErrorFallback({ error, resetErrorBoundary }) {
  return (
    <div role="alert">
      <p>Something went wrong:</p>
      <pre>{error.message}</pre>
      <button onClick={resetErrorBoundary}>Try again</button>
    </div>
  );
}

function App() {
  const jwt = tokenService.getLocalAccessToken();
  const navigation = useNavigate();
  let roles = [];
  if (jwt) {
    roles = getRolesFromJWT(jwt);
  }

  function getRolesFromJWT(jwt) {
    return jwt_decode(jwt).authorities;
  }
  
  const handleLogout = () => {
    navigation('/logout');
  }

  let adminRoutes = <></>;
  let ownerRoutes = <></>;
  let userRoutes = <></>;
  let vetRoutes = <></>;
  let publicRoutes = <></>;

  roles.forEach((role) => {
    if (role === "ADMIN") {
      adminRoutes = (
        <>
          <Route path="/users" exact={true} element={<PrivateRoute><UserListAdmin /></PrivateRoute>} />
          <Route path="/users/:username" exact={true} element={<PrivateRoute><UserEditAdmin /></PrivateRoute>} />
          <Route path="/achievements/new" exact={true} element={<PrivateRoute><AchievementEdit /></PrivateRoute>} />
          <Route path="/achievements/:achievementId" exact={true} element={<PrivateRoute><AchievementEdit /></PrivateRoute>} />
            <Route path ="/user/:userId" exact={true} element={<PrivateRoute><UserInfo /></PrivateRoute>} />
            <Route path= "/games/finished" exact={true} element={<PrivateRoute><FinishedGamesAdmin /></PrivateRoute>} />
            <Route path= "/games/inProgress" exact={true} element={<PrivateRoute><InProgressGamesAdmin /></PrivateRoute>} />
        </>
      );
    }
    if (role === "PLAYER") {
      ownerRoutes = (
        <>
          <Route path="/lobbies" exact={true} element={<PrivateRoute><LobbyListing /></PrivateRoute>} />
          <Route path="/lobbies/:gameId" exact={true} element={<PrivateRoute><Lobby /></PrivateRoute>} />
          <Route path="lobbies/new" exact={true} element={<PrivateRoute><LobbyCreation /></PrivateRoute>} />
            <Route path="/friends" exact={true} element={<PrivateRoute><FriendsListing /></PrivateRoute>} />
            <Route path="/messages" exact={true} element={<PrivateRoute><Messages /></PrivateRoute>} />
            <Route path ="/user/:userId" exact={true} element={<PrivateRoute><UserInfo /></PrivateRoute>} />
            <Route path="/users/:username" exact={true} element={<PrivateRoute><UserEditAdmin /></PrivateRoute>} />
            <Route path="/pandemic-role-quiz" exact={true} element={<PrivateRoute><UserRolePandemic /></PrivateRoute>} />
            <Route path="/pandemic-role-result/:role" exact={true} element={<PrivateRoute><ResultRole /></PrivateRoute>} />
            <Route path= "/games/inProgress" exact={true} element={<PrivateRoute><InProgressGamesAdmin /></PrivateRoute>} />
        </>
      );
    }
  });

  if (!jwt) {
    publicRoutes = (
      <>
        <Route path="/register" element={<Register />} />
        <Route path="/login" element={<Login />} />
        <Route path="/developers" element={<DevelopersList />} />
      </>
    );
  } else {
    userRoutes = (
      <>
        <Route path="/game" element={<PrivateRoute><LobbyOptions /></PrivateRoute>} />
        <Route path="/logout" element={<Logout />} />
        <Route path="/login" element={<Login />} />
        <Route path="/achievements/" exact={true} element={<PrivateRoute><AchievementList /></PrivateRoute>} />
        <Route path="/developers" element={<DevelopersList />} />
        <Route path="/game/:gameId" element={<PrivateRoute><GameMatch /></PrivateRoute>} />
          <Route path="/statistics/:userId" element ={<PrivateRoute> <StatisticsList/> </PrivateRoute>} />
          <Route path= "/top-winners" element ={<PrivateRoute> <TopWinners/> </PrivateRoute>} />
          <Route path ="/rules" element ={<PrivateRoute> <GameRules/> </PrivateRoute>} />

      </>
    );
  }

  return (
    <div>
      <ErrorBoundary FallbackComponent={ErrorFallback}>
        <AppNavbar />
        <Routes>
          <Route path="/" exact={true} element={<Home />} />
          <Route path="/currentUser" element={<CurrentUser />} />
          {publicRoutes}
          {userRoutes}
          {adminRoutes}
          {ownerRoutes}
          {vetRoutes}
        </Routes>
      </ErrorBoundary>
      {jwt && (
        <Button className="logout-button" onClick={handleLogout}>
          <i className="fas fa-sign-out-alt"></i>
        </Button>
      )}
    </div>
  );
}

export default App;
