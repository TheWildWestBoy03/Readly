import { Outlet } from "react-router-dom";
import "../styles/Header.css";
import { FontAwesomeIcon } from "@fortawesome/react-fontawesome";
import { faSearch, faShoppingBag, faShoppingCart,  } from '@fortawesome/free-solid-svg-icons';
import { useKeycloak } from "@react-keycloak/web";
import axios from 'axios';
import ShoppingCartBubbleSpeech from "../../shopping-cart/templates/ShoppingCartBubbleSpeech";
import { useEffect, useState } from "react";
import BorrowBagBubbleSpeech from "../../borrowing-bag/templates/BorrowBagBubbleSpeech";

export default function Header() {
    const {keycloak} = useKeycloak();
    const [ shoppingCartItems, setShoppingCartItems ] = useState([]);
    const [clicked, setClicked] = useState(false);
    const [borrowClicked, setBorrowClicked] = useState(false);
    const [borrowingItems, setBorrowingItems] = useState([]);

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

    async function displayShoppingCart() {
        const userId = 1;
        const url = "http://localhost:8084/api/v1/shopping-cart/get/" + userId;

        const result = await axios.get(url, { headers: { Authorization: `Bearer ${keycloak.token}`}});
        const data = result.data;
        
        setShoppingCartItems(data);
        setClicked(!clicked);

        console.log(data);
    }

    async function displayBorrowingBag() {
        const userId = 1;
        const url = "http://localhost:8084/api/v1/borrow/get-borrowings";
        const result = await axios.get(url, { headers: {Authorization: `Bearer ${keycloak.token}`}, params: { userId }});
        const data = result.data;

        console.log(data);
        setBorrowingItems(data);
        setBorrowClicked(!borrowClicked);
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
                    {keycloak.authenticated === true && <li onClick={() => displayShoppingCart()}><FontAwesomeIcon icon={faShoppingCart}></FontAwesomeIcon></li> }
                    {keycloak.authenticated === true && <li onClick={() => displayBorrowingBag()}><FontAwesomeIcon icon={faShoppingBag}></FontAwesomeIcon></li> }
                    <li><a href="/books">Book Shop</a></li>
                </nav>
            </header>
            {shoppingCartItems !== undefined && clicked === true && <ShoppingCartBubbleSpeech items={shoppingCartItems}></ShoppingCartBubbleSpeech>}
            {borrowingItems !== undefined && borrowClicked === true && <BorrowBagBubbleSpeech items={borrowingItems}></BorrowBagBubbleSpeech>}
            
            <Outlet></Outlet>
        </>
    );
}