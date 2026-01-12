import { useKeycloak } from "@react-keycloak/web";
import axios from "axios";

export default function BookCard(props: any) {
    const book = props.book;
    const { keycloak } = useKeycloak();

    async function handleShopCartAdding() {
        const url = "http://localhost:8084/api/v1/shopping-cart/save-book";
        const serializedObject = {
            userId: 1,
            author: book?.author,
            title: book?.title,
            cover: book?.cover,
            price: book?.price,
            stock: 1,
            id: book?.id
        };

        const result = await axios.post(url, serializedObject, { headers: { Authorization: `Bearer ${keycloak.token}`}})
        console.log(result);

        if (result.status === 200) {
            console.log("Item adaugat cu succes in cosul de cumparaturi");
        }

        window.location.reload();
    }

    return (
        <div className="books-card">
            <img src={book.cover} className="cover-image" onClick={() => {
            window.location.href = `/book/${book.title}`;
        }}></img>
            <div className="book-information">
                <p className="book-title-1">{book.title}</p>
                <p className="book-author">{book.author}</p>
            </div>
            <button className="add-to-cart-button" onClick={() => handleShopCartAdding()}>Add To Cart</button>
        </div>
    );
}
