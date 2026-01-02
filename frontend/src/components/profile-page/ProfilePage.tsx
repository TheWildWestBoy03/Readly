import { useKeycloak } from "@react-keycloak/web";
import AdminDashboard from "./AdminDashboard";
import AuthorDashboard from "./AuthorDashboard";
import ClientDashboard from "./ClientDashboard";

export default function ProfilePage() {
    const { keycloak } = useKeycloak();

    return (
        <>
            { keycloak.hasRealmRole("admin") === true && <AdminDashboard />}
            { keycloak.hasRealmRole("author") === true && <AuthorDashboard />}
            { keycloak.hasRealmRole("client") === true && <ClientDashboard />}
        </>
    );
}