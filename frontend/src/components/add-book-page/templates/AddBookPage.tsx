import { useKeycloak } from "@react-keycloak/web"
import '../styles/AddBookPage.css'
import axios from "axios";
import { useState, type FormEvent } from "react";

export default function AddBookPage() {
    const {keycloak} = useKeycloak();
    const [title, setTitle] = useState("");
    const [author, setAuthor] = useState("");
    const [genre, setGenre] = useState("");
    const [publishYear, setPublishYear] = useState("");
    const [cover, setCover] = useState("");
    const [stock, setStock] = useState("");
    const [price, setPrice] = useState("");
    
    async function handleSubmit(event: FormEvent) {
        event.preventDefault();

        const url = "http://localhost:8082/api/v1/books/add-new-book";
        const input = {
            title,
            author,
            genre,
            publishYear,
            cover,
            stock,
            price
        }

        const result = await axios.post(url, input, {headers: {Authorization: `Bearer ${keycloak.token}`}})
        if (result.status === 200) {
            console.log("Book saved successfully");
            window.location.href = "/dashboard";
        }
    }

    return (
        <div className="add-book-page-container">
            { keycloak.hasRealmRole('author') && 
                <form className="add-new-book" onSubmit={(e) => handleSubmit(e)}>
                    <h1 id="add_book_id" style={{textAlign: 'center', marginTop: '8px', marginBottom: '20px', color: "white"}}>Book Gateway</h1>
                    <div className="main-input-info">
                        <input type="text" placeholder="Book Title" required value={title} onChange={(e) => setTitle(e.target.value)}/>
                        <input type="text" placeholder="Book Author" required value={author} onChange={(e) => setAuthor(e.target.value)}/>
                    </div>
                    <div className="main-input-info">
                        <input type="text" placeholder="Book Genre" required value={genre} onChange={(e) => setGenre(e.target.value)}/>
                        <input type="text" placeholder="Release Year" required value={publishYear} onChange={(e) => setPublishYear(e.target.value)}/>
                    </div>
                    <div className="stock-price">
                        <input type="number" placeholder="Stock" required value={stock} onChange={(e) => setStock(e.target.value)}/>
                        <input type="text" placeholder="Price" required value={price} onChange={(e) => setPrice(e.target.value)}/>
                    </div>
                    <div className="input-group"><input type="text" placeholder="Cover Url" required value={cover} onChange={(e) => setCover(e.target.value)}/></div>
                    <button type="submit">Save Book</button>
                </form> }
            { !keycloak.hasRealmRole('author') && 
                <div>You mush be an author!</div>}
        </div>
    )
}