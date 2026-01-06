import { Outlet } from "react-router-dom";
import "../styles/Header.css";
import { FontAwesomeIcon } from "@fortawesome/react-fontawesome";
import { faSearch,  } from '@fortawesome/free-solid-svg-icons';
import { useKeycloak } from "@react-keycloak/web";
import axios from 'axios';

export default function Header() {
    const {keycloak} = useKeycloak();
    
    function handleLogout() {
        keycloak?.logout();
    }

    async function handleLogin() {
        console.log("LOGGING IN...");
        
        if (keycloak.authenticated === false) {
            keycloak?.login();
        }

        console.log(keycloak.token);
    }
    
    return (
        <>
            <header>
                <h1 className="website-logo">READLY</h1>
                <div className="search-bar">
                    <input type="text" placeholder="Search book..."></input>
                    <button>
                        <FontAwesomeIcon icon={faSearch}></FontAwesomeIcon>
                    </button>
                </div>
                <nav className="navigation-container">
                    {keycloak.authenticated === true && <li><a href="/dashboard">{keycloak.tokenParsed?.preferred_username}</a></li>}
                    {keycloak.authenticated === false && <li onClick={() => handleLogin()}>Login</li>}
                    {keycloak.authenticated === true && <li onClick={() => handleLogout()}>Logout</li>}
                    <li>Meet The Authors</li>
                    <li><a href="/books">Get Books</a></li>
                </nav>
            </header>
            <Outlet></Outlet>
        </>
    );
}