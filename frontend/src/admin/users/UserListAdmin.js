import { useState, useEffect } from "react";
import { Link } from "react-router-dom";
import { Button, ButtonGroup, Table, Modal, ModalHeader, ModalBody, ModalFooter } from "reactstrap";
import tokenService from "../../services/token.service";
import "../../static/css/admin/adminPage.css";
import getErrorModal from "../../util/getErrorModal";
import { useNavigate } from "react-router-dom";
import PaginationComponent from "../../util/PaginationComponent";
const jwt = tokenService.getLocalAccessToken();

export default function UserListAdmin() {
    const [message, setMessage] = useState(null);
    const [visible, setVisible] = useState(false);
    const [page, setPage] = useState(0);
    const [totalPages, setTotalPages] = useState(0);
    const [pageSize, setPageSize] = useState(10);
    const [users, setUsers] = useState([]);
    const [deleteModal, setDeleteModal] = useState(false);
    const [userToDelete, setUserToDelete] = useState(null);

    const navigate = useNavigate();

    useEffect(() => {
        const fetchUsers = async () => {
            const response = await fetch(`/api/v1/users?page=${page}&size=${pageSize}`, {
                headers: { Authorization: `Bearer ${jwt}` },
            });
            const data = await response.json();
            setUsers(data.content);
            setTotalPages(data.totalPages);
        };
        fetchUsers();
    }, [page, pageSize]);

    const toggleDeleteModal = (user) => {
        setUserToDelete(user);
        setDeleteModal(!deleteModal);
    };

    const handleDelete = async () => {
        try {
            const response = await fetch(`/api/v1/users/${userToDelete.id}`, {
                method: 'DELETE',
                headers: { Authorization: `Bearer ${jwt}` },
            });
            if (response.ok) {
                setUsers((prevUsers) => prevUsers.filter((user) => user.id !== userToDelete.id));
                const currentUser = tokenService.getUser();
                if (currentUser.id === userToDelete.id) {
                    tokenService.removeUser();
                    navigate("/");
                }
                setDeleteModal(false);
            } else {
                const data = await response.json();
                setMessage(data.message);
                setVisible(true);
            }
        } catch (error) {
            setMessage(error.message);
            setVisible(true);
        }
    };

    const handlePageChange = (page) => {
        setPage(page);
    };

    const handlePageSizeChange = (e) => {
        setPageSize(Number(e.target.value));
        setPage(0); // Reset to first page when page size changes
    };
    const handleViewPlayerStats = (userId) => {
        navigate(`/statistics/${userId}`);
    }

    const userList = users.map((user) => (
        <tr key={user.id}>
            <td>{user.username}</td>
            <td>{user.authority}</td>
            <td>
                <ButtonGroup>
                    <Button
                        size="sm"
                        color="primary"
                        aria-label={"edit-" + user.id}
                        tag={Link}
                        to={"/users/" + user.id}
                    >
                        Edit
                    </Button>
                    <Button
                        size="sm"
                        color="danger"
                        aria-label={"delete-" + user.id}
                        onClick={() => toggleDeleteModal(user)}
                    >
                        Delete
                    </Button>
                    {user.authority==="PLAYER" && (
                    <Button
                        size="sm"
                        color="info"
                        aria-label={"stats-" + user.id}
                        onClick={() => handleViewPlayerStats(user.id)}
                    >
                        Stats
                    </Button>
                    )}
                </ButtonGroup>
            </td>
        </tr>
    ));

    const modal = getErrorModal(setVisible, visible, message);

    return (
        <div className="admin-page-container">
            <h1 className="text-center">Users</h1>
            {modal}
            <Button color="success" tag={Link} to="/users/new">
                Add User
            </Button>
            <div className="table-container">
                <Table aria-label="users" className="mt-4">
                    <thead>
                    <tr>
                        <th>Username</th>
                        <th>Authority</th>
                        <th>Actions</th>
                    </tr>
                    </thead>
                    <tbody>{userList}</tbody>
                </Table>
                <div>
                    <label htmlFor="pageSize">Users per page: </label>
                    <select id="pageSize" value={pageSize} onChange={handlePageSizeChange}>
                        <option value={5}>5</option>
                        <option value={10}>10</option>
                        <option value={20}>20</option>
                        <option value={50}>50</option>
                    </select>
                </div>
                <PaginationComponent
                    currentPage={page}
                    totalPages={totalPages}
                    handlePageChange={handlePageChange}
                />
            </div>
            <Modal isOpen={deleteModal} toggle={() => toggleDeleteModal(null)}>
                <ModalHeader toggle={() => toggleDeleteModal(null)}>Confirm Delete</ModalHeader>
                <ModalBody>
                    Are you sure you want to delete the user {userToDelete?.username}?
                </ModalBody>
                <ModalFooter>
                    <Button color="danger" onClick={handleDelete}>Delete</Button>
                    <Button color="secondary" onClick={() => toggleDeleteModal(null)}>Cancel</Button>
                </ModalFooter>
            </Modal>
        </div>
    );
}
