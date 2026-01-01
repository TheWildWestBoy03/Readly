import axios from "axios";
import { useEffect, useState } from "react";
import "../styles/BooksPage.css"
import type Book from "../../../objects/Book";
import { useKeycloak } from "@react-keycloak/web";

export default function BooksPage(){
    const [books, setBooks] = useState<Book[]>([]);
    const {keycloak} = useKeycloak();

    useEffect(() => {
        async function fetchBooks() : Promise<void> {
            const booksUrl = "http://localhost:8082/api/v1/books/get-books";
            const booksWrapper = await axios.get(booksUrl, { headers: { Authorization: `Bearer ${keycloak.token}` } });
            setBooks(booksWrapper.data);

            console.log(booksWrapper.data);
        }

        fetchBooks();
    }, [keycloak.authenticated])

    return (
        <>
            <div className="books-page-container">
                {books.length === 0 && <span>Loading</span>}
                {books.length > 0 && books.map((book) => {
                    return <div className="books-card">
                        <img src={book.cover} className="cover-image"></img>
                        <div className="book-information">
                            <p className="book-title">{book.title}</p>
                            <p className="book-author">{book.author}</p>
                        </div>
                        <button className="add-to-cart-button">Add To Cart</button>
                    </div>
                })}

            </div>
        </>
    );
}