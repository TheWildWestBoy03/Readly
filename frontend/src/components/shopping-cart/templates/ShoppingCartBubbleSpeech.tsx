import axios from 'axios';
import '../styles/ShoppingCart.css'
import { useKeycloak } from '@react-keycloak/web';

export default function ShoppingCartBubbleSpeech(props: any) {
    const shoppingCartItems = props.items.books;
    const {keycloak} = useKeycloak();

    async function updateShoppingCart(item: any, pieces: number) {
        const url = "http://localhost:8084/api/v1/shopping-cart/update/";
        const serializedObject = {
            userId: 1,
            author: item?.author,
            title: item?.title,
            cover: item?.cover,
            price: item?.price,
            stock: pieces,
            id: item?.id
        };

        await axios.put(url, serializedObject, { headers: {Authorization: `Bearer ${keycloak.token}`}});

        window.location.reload();
    }

    async function handlePayment(event : any) {
        const url = "http://localhost:8084/api/v1/shopping-cart/pay";

        const result = await axios.post(url, { userId: 1}, { headers: { Authorization: `Bearer ${keycloak.token}`}})
        console.log(result.data);
    }

    function handleShoppingCartStuff() {
        if (shoppingCartItems === undefined) {
            return <p>Your cart is empty!</p>
        }

        return (
            shoppingCartItems.map((item: any) => {
                return (<div className="shopping-cart-bubble-speech-item">
                    <img className="shopping-cart-bubble-speech-item-picture" src={item.cover}></img>
                    <div>
                        <div className="shopping-cart-bubble-pricing">
                            <input type="number" defaultValue={item.stock} min={0} onChange={(e) => updateShoppingCart(item, e.target.value)}></input>
                            <p style={{fontWeight: '900'}} >{Number(item?.price.toFixed(2) * item.stock)} lei</p>
                        </div>
                    </div>
                </div>)
            }))
    }
    
    return (
        <div className="shopping-cart-bubble-speech">
            {handleShoppingCartStuff()}
            {shoppingCartItems !== undefined && <button style={{borderRadius: '16px', color: 'white', backgroundColor: 'black',
                                                                padding: '16px 48px', display: 'flex', margin: '16px auto', 
                                                                fontWeight: '900', alignItems: 'center'
            }} onClick={(e) => handlePayment(e)}>Pay</button>}
        </div>
    )
}