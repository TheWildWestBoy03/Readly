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
            <p className="welcome-message">Welcome, administrator { keycloak.tokenParsed?.preferred_username} </p>
            <div className="sidebar-actions">
                <ul className="monitorization-container">
                    <li><a href="/admin/authors-monitorization">Monitor Authors</a></li>
                    <li><a href="/admin/metrics-monitorization">Monitor Performance</a></li>
                    <li onClick={() => displayToken()}>Monitor Loading</li>
                    <p>Powered by Prometheus</p>
                </ul>
                <ul className="crud-operations">
                    <li><a href="/admin/demote-authors">Demote Authors</a></li>
                    <li><a href="/admin/delete-headquarters">Delete Headquarters</a></li>
                    <li><a href="/admin/add-new-headquarter">Add Headquarter</a></li>
                    <li onClick={() => addDumpBooks()}>Add Books</li>
                    <p>Powered by friendship</p>
                </ul>
            </div>
        </div>
    )
}