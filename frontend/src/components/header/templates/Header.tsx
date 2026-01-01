import { Outlet } from "react-router-dom";
import "../styles/Header.css";
import { FontAwesomeIcon } from "@fortawesome/react-fontawesome";
import { faSearch,  } from '@fortawesome/free-solid-svg-icons';
import { useKeycloak } from "@react-keycloak/web";
import axios from 'axios';

export default function Header() {
    const {keycloak} = useKeycloak();
    
    async function handleLogin() {
        console.log("LOGGING IN...");
        
        if (keycloak.authenticated === false) {
            keycloak?.login();
        }

        console.log(keycloak.token);

        const config = {
            headers: { Authorization: `Bearer ${keycloak.token}` }
        };
        const result = await axios.post("http://localhost:8082/api/v1/books/add-books", {}, config);
        console.log(result.data);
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
                    <li>Help</li>
                    <li onClick={() => handleLogin()}>Login</li>
                    <li>Meet The Authors</li>
                    <li><a href="/books">Get Books</a></li>
                </nav>
            </header>
            <Outlet></Outlet>
        </>
    );
}