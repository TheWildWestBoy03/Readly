import { useEffect, useState } from 'react'
import '../styles/BookPage.css'
import type Book from '../../../objects/Book';
import { useParams } from 'react-router-dom';
import { useKeycloak } from '@react-keycloak/web';
import axios from 'axios';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';
import { faArrowLeft, faGreaterThan, faLongArrowLeft } from '@fortawesome/free-solid-svg-icons';
import ReviewContainer from './ReviewContainer';
import type Review from '../../../objects/Review';
import ReviewPiece from './ReviewPiece';

export default function BookPage() {
    const [book, setBook] = useState<Book>();
    const { bookName } = useParams<{ bookName: string }>();
    const { keycloak } = useKeycloak();
    const [ userLeavingReview, setUserLeavingReview ] = useState<boolean>(false);
    const [ reviewContainerStyle, setReviewContainerStyle ] = useState({});
    const [ reviews, setReviews ] = useState<Review[]>([]);
    const [loaded, setLoaded] = useState<boolean>(false);

    useEffect(() => {
        async function fetchBook() {
            const url = "/api/v1/books/get-book-db/" + bookName;
            console.log(url);

            const result = await axios.get(url);
            setBook(result.data as Book);

            console.log(result.data);
        }

        async function fetchReviews() {
            const url = "/api/v1/reviews/reviews/books/" + book?.id;
            const result = await axios.get(url, {headers : { Authorization: `Bearer ${keycloak.token}`}});

            const data = result.data;
            setReviews(data);

            console.log(reviews);
        }

        fetchBook();
        fetchReviews();

        setLoaded(true);
    }, [keycloak.authenticated, book?.id]);

    function handleChildData(data : any) {
        setUserLeavingReview(data);
    }

    async function handleShoppingCart() {
        const url = "/api/v1/shopping-cart/save-book";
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
    async function handleBorrowBagAdding() {
        const url = "/api/v1/borrow/save-book";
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
            console.log("Item adaugat cu succes in lista cu carti imprumutate");
        }

        window.location.reload();
    }

    function checkLoadingStatus() {
        if (loaded === true) {
            return (<div className='book-page-container'>
            <div className='book-details-container'>
                <img src={book?.cover} className='cover-image'></img>
                <div className='book-details'>
                    <div className='book-information-container'>
                        <h3 className='book-title'>{book?.title}</h3>
                        <p className='book-author'><b>{book?.author}</b></p>
                        <p className='book-mean-rating'>0 / 10</p>
                        <h4 className='book-price'>{Number(book?.price.toFixed(2))} lei</h4>
                    </div>
                    <div className='btn-container-book'>
                        <button onClick={() => handleShoppingCart()}>Add to Cart</button>
                        <button onClick={() => handleBorrowBagAdding()}>Proceed to Borrow</button>
                    </div>
                </div>
            </div>
            <div className='reviews-page'>
                <h1><a>Reviews</a><FontAwesomeIcon icon={ faGreaterThan } style={{ marginLeft: '10px', fontSize: '16px'}}></FontAwesomeIcon></h1>
                <div className='review-attention'>
                    <p>Your opinion matters to us.</p>
                    <button onClick={() => {
                        setUserLeavingReview(!userLeavingReview);
                        setReviewContainerStyle({ display: 'block', position: 'absolute'})
                    }}>Add Review +</button>
                </div>
            </div>
            <ReviewContainer handleClosingYourself={ handleChildData } book={book} style={{right: userLeavingReview === true ? "0px" : "-30vw"}}></ReviewContainer>
            <div className='reviews-list-container'>
                {reviews.map((review) => {
                    return <ReviewPiece review={review}></ReviewPiece>
                })}
            </div>
        </div>)
        }

        return (
            <div className='book-page-container'>
                Loading
        </div>
        )
    }

    return (
        checkLoadingStatus()
    )
}