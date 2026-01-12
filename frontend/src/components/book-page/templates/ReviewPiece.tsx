import '../styles/BookPage.css'

export default function ReviewPiece(props: any) {
    return (
        <>
            <div className="review-container-1">
                <p style={{marginBottom: '16px', textAlign: 'center'}}>{props.review.title}</p>
                <p>{props.review.body}</p>
                <div className="rating-circle">{props.review.rating}</div>
                <div className="by-who-container">{props.review.username}</div>
            </div>
        </>
    )
}