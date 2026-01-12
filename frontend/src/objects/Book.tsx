import type Review from "./Review";

export default interface Book {
    id: number,
    title: string,
    author: string,
    cover: string,
    genres: string[],
    first_publish_year: number,
    price: number,
    reviews: Review[];
};