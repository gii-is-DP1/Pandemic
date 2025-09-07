import {useEffect, useState} from "react";
import {Link, useNavigate, useParams} from "react-router-dom";
import {Button} from "reactstrap";
import tokenService from "../services/token.service";
import getErrorModal from "../util/getErrorModal";
import GameTable from "../util/GameTable";
import PaginationComponent from "../util/PaginationComponent";
import "../static/css/user_info/user_info.css";

const jwt = tokenService.getLocalAccessToken();

export default function UserDetails() {
    const { userId } = useParams();
    const navigate = useNavigate();
    const [user, setUser] = useState({});
    const [finishedGames, setFinishedGames] = useState([]);
    const [message, setMessage] = useState(null);
    const [visible, setVisible] = useState(false);
    const [currentPage, setCurrentPage] = useState(0);
    const [totalPages, setTotalPages] = useState(0);
    const [pageSize, setPageSize] = useState(10);
    const [file, setFile] = useState(null);
    const [profileImageUrl, setProfileImageUrl] = useState("https://via.placeholder.com/150");

    useEffect(() => {
        const fetchUser = async () => {
            const response = await fetch(`/api/v1/users/${userId}`, {
                headers: { Authorization: `Bearer ${jwt}` },
            });
            const data = await response.json();
            setUser(data);
        };

        const fetchFinishedGames = async (page = 0, size = 10) => {
            const response = await fetch(`/api/v1/games/finished/${userId}?page=${page}&size=${size}`, {
                headers: { Authorization: `Bearer ${jwt}` },
            });
            const data = await response.json();
            setFinishedGames(data.content);
            setTotalPages(data.totalPages);
        };

        const fetchProfileImageUrl = async (path) => {
            if (!path) {
                return "https://via.placeholder.com/150";
            }
            const filename = path.split("uploads\\")[1];
            try {
                const response = await fetch(`/api/v1/images/${filename}`, {
                    method: "GET",
                    headers: {
                        Authorization: `Bearer ${jwt}`,
                    },
                });
                if (response.ok) {
                    return URL.createObjectURL(await response.blob());
                } else {
                    return "https://via.placeholder.com/150";
                }
            } catch (error) {
                setMessage(error.message);
                setVisible(true);
                return "https://via.placeholder.com/150";
            }
        };

        fetchUser();
        fetchFinishedGames(currentPage, pageSize);
        fetchProfileImageUrl(user.profileImage).then(setProfileImageUrl);
    }, [userId, currentPage, pageSize, user.profileImage]);

    const deleteProfile = async () => {
        if (window.confirm("Are you sure you want to delete your profile?")) {
            try {
                await fetch(`/api/v1/users/${userId}`, {
                    method: "DELETE",
                    headers: { Authorization: `Bearer ${jwt}` },
                });
                tokenService.removeUser();
                navigate("/");
            } catch (error) {
                setMessage(error.message);
                setVisible(true);
            }
        }
    };

    const handlePageChange = (page) => {
        setCurrentPage(page);
    };

    const handlePageSizeChange = (e) => {
        setPageSize(Number(e.target.value));
        setCurrentPage(0); // Reset to first page when page size changes
    };

    const handleFileChange = (e) => {
        setFile(e.target.files[0]);
        setMessage(""); // Clear the message when a file is selected
    };

    const handleProfilePictureChange = async () => {
        if (!file) {
            setMessage("Please select a file before uploading.");
            return;
        }

        const formData = new FormData();
        formData.append("file", file);

        try {
            const response = await fetch(`/api/v1/users/${userId}/profile-picture`, {
                method: "PUT",
                headers: {
                    Authorization: `Bearer ${jwt}`,
                },
                body: formData,
            });

            if (!response.ok) {
                const errorText = await response.text();
                throw new Error(errorText);
            }

            const data = await response.json();
            setUser(data);
        } catch (error) {
            setMessage(error.message);
            setVisible(true);
        }
    };

    const modal = getErrorModal(setVisible, visible, message);

    return (
        <div className="profile-page">
            {modal}
            <div className="profile-container">
                <div className="profile-header">
                    <img
                        src={profileImageUrl}
                        alt="User Avatar"
                        className="profile-avatar"
                    />
                    <h1 className="profile-username">{user.username}</h1>
                    <div className="profile-buttons">
                        <Button
                            color="primary"
                            tag={Link}
                            to={`/users/${user.id}`}
                            className="profile-button"
                        >
                            Edit Profile
                        </Button>
                        <Button
                            color="danger"
                            onClick={deleteProfile}
                            className="profile-button"
                        >
                            Delete Profile
                        </Button>
                    </div>
                    <div className="profile-picture-upload">
                        <input type="file" onChange={handleFileChange} />
                        <Button
                            color="secondary"
                            onClick={handleProfilePictureChange}
                            className="profile-button"
                        >
                            Change Profile Picture
                        </Button>
                        {message && <p className="error-message">{message}</p>}
                    </div>
                    {user.authority === "PLAYER" && (
                        <div className="profile-role-button">
                            <Button
                                color="info"
                                className="discover-role-button"
                                tag={Link}
                                to="/pandemic-role-quiz"
                            >
                                ¿Quieres saber tu rol en una pandemia?
                            </Button>
                        </div>
                    )}
                </div>
                {user.authority === "PLAYER" && (
                    <div className="profile-content">
                        <div className="profile-section">
                            <h2 className="section-title">Completed Games</h2>
                            <div>
                                <label htmlFor="pageSize">Games per page: </label>
                                <select id="pageSize" value={pageSize} onChange={handlePageSizeChange}>
                                    <option value={5}>5</option>
                                    <option value={10}>10</option>
                                    <option value={20}>20</option>
                                    <option value={50}>50</option>
                                </select>
                            </div>
                            {finishedGames.length > 0 ? (
                                <>
                                    <GameTable games={finishedGames} className="dark"/>
                                    <PaginationComponent
                                        currentPage={currentPage}
                                        totalPages={totalPages}
                                        handlePageChange={handlePageChange}
                                    />
                                </>
                            ) : (
                                <p className="no-games">No games played yet.</p>
                            )}
                        </div>
                    </div>
                )}
            </div>
        </div>
    );
}
