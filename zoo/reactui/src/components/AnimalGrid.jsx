import React, { useState, useEffect, useRef } from "react";
import "../styles/AnimalGrid.css";
import placeholderImage from "../assets/placeholder.png";
import Dropdown from "../components/UiBlocks/Dropdown";
import {
  ArrowDown01,
  ArrowDown10,
  ArrowDownAZ,
  ArrowDownZA,
  Search,
  ShoppingCart,
  CirclePlus,
  Apple,
} from "lucide-react";
import Cart from "./Cart.jsx";

import { getAnimals, getMyCart } from "./API/APIfunctions.jsx";

const exampleAnimals = [
  {
    id: "ex-1",
    image: placeholderImage,
    species: "Lion",
    price: "5000,-",
    diet: "CARNIVORE",
  },
  {
    id: "ex-2",
    image: placeholderImage,
    species: "Tiger",
    price: "6000,-",
    diet: "CARNIVORE",
  },
  {
    id: "ex-3",
    image: placeholderImage,
    species: "Bear",
    price: "4000,-",
    diet: "OMNIVORE",
  },
  {
    id: "ex-4",
    image: placeholderImage,
    species: "Elephant",
    price: "10000,-",
    diet: "HERBIVORE",
  },
  {
    id: "ex-5",
    image: placeholderImage,
    species: "Giraffe",
    price: "7000,-",
    diet: "HERBIVORE",
  },
  {
    id: "ex-6",
    image: placeholderImage,
    species: "Zebra",
    price: "3000,-",
    diet: "HERBIVORE",
  },
  {
    id: "ex-7",
    image: placeholderImage,
    species: "Kangaroo",
    price: "3500,-",
    diet: "HERBIVORE",
  },
  {
    id: "ex-8",
    image: placeholderImage,
    species: "Panda",
    price: "8000,-",
    diet: "HERBIVORE",
  },
];

const filterOptions = [
  { label: "Price low-high", value: "price-asc", symbol: <ArrowDown01 /> },
  { label: "Price high-low", value: "price-desc", symbol: <ArrowDown10 /> },
  { label: "Species: A-Z", value: "name-asc", symbol: <ArrowDownAZ /> },
  { label: "Species: Z-A", value: "name-desc", symbol: <ArrowDownZA /> },
  { label: "Diet", value: "diet", symbol: <Apple /> },
];

function AnimalCard({ animal }) {
  // Fetch pic via Vite-proxy -> backend:8080 wihtout  CORS
  const imgUrl = `/pictures/AnimalsITP/${encodeURIComponent(`${animal.species}ITP`)}.jpg`;

  return (
    <div className="animal">
      <div className="animalTextDiv">
        <p>{animal.species}</p>
        <p>{animal.price}</p>
      </div>
      <div>
        <img
          className="animalImg"
          src={imgUrl}
          onError={(e) => {
            e.currentTarget.onerror = null;
            e.currentTarget.src = placeholderImage;
          }}
          alt={animal.species ?? "animal"}
        />
        <p className="animalDiet">{animal.diet}</p>
      </div>
    </div>
  );
}

function AnimalGrid() {
  const [animals, setAnimals] = useState([]);
  const [search, setSearch] = useState("");
  const [openCart, setOpenCart] = useState(false);
  const [cart, setCart] = useState([]);
  const [username, setUsername] = useState("");
  const dropdownRef = useRef(null);
  const closedByOutsideRef = useRef(null);

  // Close cart view when clicking out of it
  useEffect(() => {
    const handleClickOutside = (event) => {
      if (dropdownRef.current && !dropdownRef.current.contains(event.target)) {
        setOpenCart(false);
        closedByOutsideRef.current = true;
      }
    };
    document.addEventListener("mousedown", handleClickOutside);
    return () => document.removeEventListener("mousedown", handleClickOutside);
  }, []);

  // Fetch cart and animals from backend.
  useEffect(() => {
    const user = localStorage.getItem("user") || "";
    setUsername(user);

    (async () => {
      try {
        const animalsResponse = await getAnimals(); // GET /api/animals
        setAnimals(animalsResponse || []);

        if (user) {
          const cartResponse = await getMyCart(user); // GET /api/cart/mycart?username=...
          const data = cartResponse?.data;
          if (Array.isArray(data) && data.length > 0) {
            setCart(data);
          }
        }
      } catch (err) {
        console.error("Error fetching data:", err);
        setAnimals([]);
      }
    })();
  }, []);

  const parsePrice = (p) => {
    if (p == null) return 0;
    const digits = String(p).replace(/\D/g, "");
    return digits ? parseInt(digits, 10) : 0;
  };

  const handleCart = () => {
    if (closedByOutsideRef.current) {
      closedByOutsideRef.current = false;
      return;
    }
    setOpenCart((prev) => !prev);
  };

  const handleAddAnimal = (animal) => {
    const uniqueId = animal.id || animal.species;
    const animalWithId = { ...animal, id: uniqueId };

    setCart((prevCart) => {
      const existing = prevCart.find((i) => i.id === uniqueId);
      return existing
        ? prevCart.map((i) =>
            i.id === uniqueId ? { ...i, quantity: i.quantity + 1 } : i,
          )
        : [...prevCart, { ...animalWithId, quantity: 1 }];
    });
  };

  const handleUpdateQuantity = (animalId, newQuantity) => {
    if (newQuantity < 1) return;
    setCart((prevCart) =>
      prevCart.map((i) =>
        i.id === animalId ? { ...i, quantity: newQuantity } : i,
      ),
    );
  };

  const handleRemoveItem = (animalId) => {
    setCart((prevCart) => prevCart.filter((i) => i.id !== animalId));
  };

  const handleFilterSelect = (option) => {
    if (!option?.value) return;
    const dataToShow = animals.length > 0 ? [...animals] : [...exampleAnimals];

    switch (option.value) {
      case "price-asc":
        dataToShow.sort((a, b) => parsePrice(a.price) - parsePrice(b.price));
        break;
      case "price-desc":
        dataToShow.sort((a, b) => parsePrice(b.price) - parsePrice(a.price));
        break;
      case "name-asc":
        dataToShow.sort((a, b) =>
          (a.species || "").localeCompare(b.species || ""),
        );
        break;
      case "name-desc":
        dataToShow.sort((a, b) =>
          (b.species || "").localeCompare(a.species || ""),
        );
        break;
      case "diet":
        dataToShow.sort((a, b) => (a.diet || "").localeCompare(b.diet || ""));
        break;
      default:
        break;
    }
    setAnimals(dataToShow);
  };

  const dataToShow = animals.length > 0 ? animals : exampleAnimals;

  const filtered = dataToShow.filter((a) =>
    !search
      ? true
      : (a.species || "").toLowerCase().includes(search.toLowerCase()),
  );

  const rows =
    filtered.length > 0 ? (
      filtered.map((animal, index) => (
        <div key={animal.id || index} className="animalCardWrapper">
          <AnimalCard animal={animal} />
          <button
            onClick={() => handleAddAnimal(animal)}
            className="addAnimalButton"
          >
            <CirclePlus size={30} />
          </button>
        </div>
      ))
    ) : (
      <p key="no-results" className="noResults">
        Ingen resultater
      </p>
    );

  return (
    <div>
      <div className="filterBar">
        <div className="searchContainer">
          <Search className="searchIcon" size={20} />
          <input
            className="search"
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            placeholder="Søk etter dyr"
          />
        </div>

        <Dropdown options={filterOptions} onSelect={handleFilterSelect} />

        <button onClick={handleCart} className="cartButton">
          <ShoppingCart size={24} />
          {cart.length > 0 && <span className="cartBadge">{cart.length}</span>}
        </button>

        {openCart && (
          <div
            style={{ position: "absolute", right: 0, top: 0 }}
            ref={dropdownRef}
          >
            <Cart
              cartItems={cart}
              onUpdateQuantity={handleUpdateQuantity}
              onRemoveItem={handleRemoveItem}
              username={username}
            />
          </div>
        )}
      </div>

      <div className="animalGrid">{rows}</div>
    </div>
  );
}

export default AnimalGrid;
