export default function BookCard(props: any) {
    const book = props.book;

    return (
        <div className="books-card">
            <img src={book.cover} className="cover-image"></img>
            <div className="book-information">
                <p className="book-title">{book.title}</p>
                <p className="book-author">{book.author}</p>
            </div>
            <button className="add-to-cart-button">Add To Cart</button>
        </div>
    );
}
