import { FontAwesomeIcon } from '@fortawesome/react-fontawesome'
import '../styles/BookPage.css'
import { faX } from '@fortawesome/free-solid-svg-icons'
import { useEffect, useState, type FormEvent } from 'react'
import axios from 'axios';
import { useKeycloak } from '@react-keycloak/web';

export default function ReviewContainer(props: any) {
    const [userReviewTitle, setUserReviewTitle] = useState();
    const [userReviewBody, setUserReviewBody] = useState("");
    const [submitted, setSubmitted] = useState<boolean>(false);
    const [rating, setRating] = useState<number>(0);
    const {keycloak} = useKeycloak();

    async function submitReview(e : FormEvent) {
        e.preventDefault();

        console.log(userReviewTitle + " " + userReviewBody);
        const url = "http://localhost:8083/api/v1/reviews/reviews/add";
        const reviewDto = {
            title: userReviewTitle,
            body: userReviewBody,
            userId: 1,
            bookId: props.book.id,
            rating: rating
        }

        const result = await axios.post(url, reviewDto, { headers: { Authorization: `Bearer ${keycloak.token}` }});

        console.log(result.data);
        setSubmitted(true);
    }

    function exitReviewSlide(event: any) {
        props.handleClosingYourself(false);
    }

    function handleContent() {
        if (submitted === false) {
            return (
                <div className="user-review-container" style={props.style}>
                    <div className='review-container-upper-buttons'>
                        <button className='exit-review-state' onClick={(e) => exitReviewSlide(e)}><FontAwesomeIcon icon={ faX }></FontAwesomeIcon></button>
                    </div>
                    {props.book !== undefined && 
                        <div className='review-book-information'>
                            <img className="review-book-information-cover" src={props.book.cover}></img>
                            <div className='review-book-information-super'>
                                <p className='review-book-title'>{props.book.title}</p>
                                <p className='review-book-meta'>
                                    <span>{props.book.author}</span> 
                                    <span>{props.book.first_publish_year}</span> 
                                    <span style={{textTransform: 'capitalize'}}>{props.book.genre}</span> 
                                </p>
                                <p className='review-book-user-review'>User Review</p>
                            </div>
                        </div> }
                    <form className='review-form' onSubmit={(e) => submitReview(e)}>
                        <input className='review-title' type="text" placeholder='Review Title' onChange={(e: any) => {setUserReviewTitle(e.target.value);}}></input>
                        <textarea className='review-body' placeholder='Review Body' rows={15} onChange={(e: any) => setUserReviewBody(e.target.value)}></textarea>
                        <input className='review-title' type="number" max={10} min={0} onChange={(e: any) => {setRating(e.target.value)}}/>
                        <button type="submit">Submit Review</button>
                    </form>
                </div>
            )
        }

        return (
            <div className="user-review-container" style={props.style}>
                <div className='review-container-upper-buttons'>
                    <button className='exit-review-state' onClick={(e) => exitReviewSlide(e)}><FontAwesomeIcon icon={ faX }></FontAwesomeIcon></button>
                </div>
                {props.book !== undefined && 
                    <div className='review-book-information'>
                        <img className="review-book-information-cover" src={props.book.cover}></img>
                        <div className='review-book-information-super'>
                            <p className='review-book-title'>{props.book.title}</p>
                            <p className='review-book-meta'>
                                <span>{props.book.author}</span> 
                                <span>{props.book.first_publish_year}</span> 
                                <span style={{textTransform: 'capitalize'}}>{props.book.genre}</span> 
                            </p>
                            <p className='review-book-user-review'>User Review</p>
                        </div>
                    </div> }
                    <div className='resulted'> <p> Your Review was saved successfully!</p> </div>
            </div>
        )
    }

    return (
        handleContent()
    )
}