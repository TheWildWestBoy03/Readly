import { useKeycloak } from "@react-keycloak/web"
import "./styles/ProfilePage.css"
import axios from "axios";

export default function AdminDashboard() {
    const {keycloak} = useKeycloak();

    function displayToken() {
        console.log(keycloak.token);
    }

    async function addDumpBooks() {
        const config = {
            headers: { Authorization: `Bearer ${keycloak.token}` }
        };
        
        console.log(keycloak.token);
        const result = await axios.post("http://localhost:8082/api/v1/books/add-books", {}, config);
        console.log(result.data);
    }

    return (
        <div className="dashboard">
            <p className="welcome-message">Welcome, { keycloak.tokenParsed?.preferred_username} </p>
            <div className="sidebar-actions">
                <ul className="monitorization-container">
                    <li onClick={() => displayToken()}><a href="#">Monitor Activity</a></li>
                    <p>Powered by Prometheus</p>
                </ul>
                <ul className="crud-operations">
                    <li><a href="/admin/delete-books">Delete Your Books</a></li>
                    <li><a href="/admin/refill-books">Refill Your Books</a></li>
                    <li><a href="/admin/add-new-books">Add New Books</a></li>
                    <p>Powered by friendship</p>
                </ul>
            </div>
        </div>
    )
}