import { useKeycloak } from "@react-keycloak/web";
import axios from "axios";
import '../../shopping-cart/styles/ShoppingCart.css'

export default function BorrowBagBubbleSpeech(props: any) {
    const borrowItems = props.items;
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
    
        async function handleBorrowing(event : any) {
            const url = "http://localhost:8084/api/v1/borrow/borrow";
    
            const result = await axios.post(url, { userId: 1}, { headers: { Authorization: `Bearer ${keycloak.token}`}})
            console.log(result.data);
        }
    
        function handleShoppingCartStuff() {
            if (borrowItems === undefined) {
                return <p>No chosen borrowing books!</p>
            }

            if (borrowItems !== undefined && borrowItems.length === 0) {
                return <p>No chosen borrowing books!</p>
            }
    
            return (
                borrowItems.map((item: any) => {
                    return (<div className="shopping-cart-bubble-speech-item">
                        <img className="shopping-cart-bubble-speech-item-picture" src={item.cover}></img>
                        <div>
                            <div className="shopping-cart-bubble-pricing">
                            </div>
                        </div>
                    </div>)
                }))
        }

        return (
            <div className="shopping-cart-bubble-speech">
                {handleShoppingCartStuff()}
                {borrowItems !== undefined && borrowItems.length > 0 && <button style={{borderRadius: '16px', color: 'white', backgroundColor: 'black',
                                                                    padding: '16px 48px', display: 'flex', margin: '16px auto', 
                                                                    fontWeight: '900', alignItems: 'center'
                }} onClick={(e) => handleBorrowing(e)}>Borrow</button>}
            </div>
        )
}