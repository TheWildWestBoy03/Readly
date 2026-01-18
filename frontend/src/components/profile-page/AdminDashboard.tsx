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
        const result = await axios.post("/api/v1/books/add-books", {}, config);
        console.log(result.data);
    }

    return (
        <div className="dashboard">
            <p className="welcome-message">Welcome, administrator { keycloak.tokenParsed?.preferred_username} </p>
            <div className="sidebar-actions">
                <ul className="monitorization-container">
                    <li><a href="http://localhost:3000/d/alqdmvn/accesarile-cartilor-in-general">Monitor Authors</a></li>
                    <li><a href="http://localhost:3000/d/alngrhp/cpu-usage-dashboard">Monitor CPU</a></li>
                    <li><a href="http://localhost:3000/d/alh48ww/notification-service-replicas">Notification Monitoring</a></li>
                    <li onClick={() => displayToken()}>Monitor Loading</li>
                    <p>Powered by Prometheus</p>
                </ul>
                <ul className="crud-operations">
                    <li><a href="http://keycloak:8080/admin/master/console">Demote Authors</a></li>
                    <li><a href="/admin/delete-headquarters">Delete Headquarters</a></li>
                    <li><a href="/admin/add-new-headquarter">Add Headquarter</a></li>
                    <p>Powered by friendship</p>
                </ul>
            </div>
        </div>
    )
}