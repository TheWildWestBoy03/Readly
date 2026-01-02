import { useKeycloak } from "@react-keycloak/web"
import "./styles/ProfilePage.css"

export default function ClientDashboard() {
    const {keycloak} = useKeycloak();

    return (
        <div className="dashboard">
            <p className="welcome-message">Welcome, { keycloak.tokenParsed?.preferred_username} </p>
        </div>
    )
}