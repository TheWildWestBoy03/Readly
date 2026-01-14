import { useKeycloak } from "@react-keycloak/web"
import "./styles/ProfilePage.css"
import axios from "axios";
import { FontAwesomeIcon } from "@fortawesome/react-fontawesome";
import { faGreaterThan, faLessThan } from "@fortawesome/free-solid-svg-icons";
import { useEffect, useState } from "react";

export default function AdminDashboard() {
    const {keycloak} = useKeycloak();
    const [ authorBooks, setAuthorBooks ] = useState([]);

    useEffect(() => {
        async function fetchAuthorBooks() {
            const url = "http://localhost:8082/api/v1/books/get-author-books";
            const result = await axios.get(url, {headers: {Authorization: `Bearer ${keycloak.token}`}});
            setAuthorBooks(result.data);

            console.log(result);
            console.log(result.data);
        }

        fetchAuthorBooks();
    }, [])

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

    function handleCarouselMovement(direction: String) {
        const ul = document.getElementById('carousel');
        const distance = ul?.clientWidth;
        if (ul == null || distance === undefined) return;
        ul.scrollBy({
            left: direction === 'left' ? -distance : distance,
            behavior: "smooth"
        })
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
                    <li><a href="/delete-books">Delete Your Books</a></li>
                    <li><a href="/refill-books">Refill Your Books</a></li>
                    <li><a href="/add-new-book">Add New Book</a></li>
                    <p>Powered by friendship</p>
                </ul>
            </div>
            <div className="your-books-carousel">
                <button className="left nav-btn" onClick={() => handleCarouselMovement('left')}><FontAwesomeIcon icon={faLessThan}></FontAwesomeIcon></button>
                <button className="right nav-btn" onClick={() => handleCarouselMovement('right')}><FontAwesomeIcon icon={faGreaterThan}></FontAwesomeIcon></button>
                <ul id="carousel">
                    { authorBooks.map((book: any) => <li><img src={book.cover}></img></li>)}
                </ul>
            </div>
        </div>
    )
}