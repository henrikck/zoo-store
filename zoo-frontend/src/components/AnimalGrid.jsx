import '../styles/AnimalGrid.css'
import placeholderImage from "../assets/placeholder.png"

const placeholderName = "Navn på dyr"
const placeholderPrice = "Pris på dyr"
const numOfPlaceholderAnimals = 10

function Animal(imagePath, name, price) {
    return (
        <div className="animal">
            <div className="animalTextDiv">
                <p>{name}</p>
                <p>{price}</p>
            </div>
            <img className="animalImg" src={imagePath} alt="animal" />
        </div>
    )
}

function AnimalGrid() {
    const rows = []
    for (let index = 0; index < numOfPlaceholderAnimals; index++) {
        rows.push(Animal(placeholderImage, placeholderName, placeholderPrice))
    } 

    return (
        <div className="animalGrid">
            {rows}
        </div>
    )
}
export default AnimalGrid