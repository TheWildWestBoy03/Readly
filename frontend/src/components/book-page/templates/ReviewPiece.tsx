import axios from 'axios';
import '../styles/BookPage.css'
import { useKeycloak } from '@react-keycloak/web';

export default function ReviewPiece(props: any) {
    const { keycloak } = useKeycloak();

    async function deleteReview() {
        const url = "/api/v1/reviews/reviews/delete/" + props.review.id;
        const result = await axios.delete(url, {headers: {Authorization: `Bearer ${keycloak.token}`}});
        const data = result.data;
        console.log(data);
    }

    return (
        <>
            <div className="review-container-1">
                <p style={{marginBottom: '16px', textAlign: 'center'}}>{props.review.title}</p>
                <p>{props.review.body}</p>
                <div className="rating-circle">{props.review.rating}</div>
                <div className="by-who-container">{props.review.username}</div>
                {keycloak.hasRealmRole("admin") && <button className='delete-review-button' onClick={() => deleteReview()}>X</button>}
            </div>
        </>
    )
}