import React, {useState, useEffect} from "react"
import axios from "axios"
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
    const [animals, setAnimals] = useState([]);
    useEffect(() => {
        axios.get("http://localhost:3001/api/animals")
        .then(response => {
            setAnimals(response.data);
        })
        .catch(error => {
            console.error(error);
        })
    }, []);

    const rows = []
    console.log(animals.length);
    if (animals.length != 0) {
        for (let i = 0; i < animals.length; i++) {
            rows.push(Animal(animals[i].image, animals[i].name, animals[i].price))
        }    
    } else {
        for (let i = 0; i < numOfPlaceholderAnimals; i++) {
            rows.push(Animal(placeholderImage, placeholderName, placeholderPrice))
        } 
    }


    return (
        <div className="animalGrid">
            {rows}
        </div>
    )
}
export default AnimalGrid