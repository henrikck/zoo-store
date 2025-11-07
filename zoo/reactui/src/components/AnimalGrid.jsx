import React, { useState, useEffect, useRef } from "react";
import axios from "axios";
import "../styles/AnimalGrid.css";
import placeholderImage from "../assets/placeholder.png";
import Dropdown from "../components/UiBlocks/Dropdown";
import {
  ArrowDown01,
  ArrowUpAZ,
  ArrowDown10,
  ArrowDownAZ,
  ArrowDownZA,
  Search,
  LogIn,
  ShoppingCart,
  CirclePlus,
  Apple,
} from "lucide-react";
import Cart from "./Cart.jsx";

const backend = "http://localhost:8080";

const exampleAnimals = [
  { id: "ex-1", image: placeholderImage, species: "Lion", price: "5000,-" },
  { id: "ex-2", image: placeholderImage, species: "Tiger", price: "6000,-" },
  { id: "ex-3", image: placeholderImage, species: "Bear", price: "4000,-" },
  {
    id: "ex-4",
    image: placeholderImage,
    species: "Elephant",
    price: "10000,-",
  },
  { id: "ex-5", image: placeholderImage, species: "Giraffe", price: "7000,-" },
  { id: "ex-6", image: placeholderImage, species: "Zebra", price: "3000,-" },
  { id: "ex-7", image: placeholderImage, species: "Kangaroo", price: "3500,-" },
  { id: "ex-8", image: placeholderImage, species: "Panda", price: "8000,-" },
];
const filterOptions = [
  { label: "Price low-high", value: "price-asc", symbol: <ArrowDown01 /> },
  { label: "Price high-low", value: "price-desc", symbol: <ArrowDown10 /> },
  { label: "Species: A-Z", value: "name-asc", symbol: <ArrowDownAZ /> },
  { label: "Species: Z-A", value: "name-desc", symbol: <ArrowDownZA /> },
  { label: "Diet", value: "diet", symbol: <Apple /> },
];

function AnimalCard({ animal }) {
  const imgUrl = `${backend}/pictures/AnimalsITP/${encodeURIComponent(`${animal.species}ITP`)}.jpg`;

  return (
    <div className="animal">
      <div className="animalTextDiv">
        <p>{animal.species}</p>
        <p>{animal.price} kr</p>
      </div>
      <div>
        <img
          className="animalImg"
          src={imgUrl}
          onError={(e) => {
            e.target.onerror = null;
            e.target.src = placeholderImage;
          }}
          alt="animal"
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
  const dropdownRef = useRef(null);
  const [username, setUsername] = useState("");
  const closedByOutsideRef = useRef(null);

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

  useEffect(() => {
    const user = localStorage.getItem("user");
    setUsername(user);

    const fetchData = async () => {
      try {
        const animalsResponse = await axios.get(`${backend}/api/animals`);
        setAnimals(animalsResponse.data || []);

        if (user) {
          const cartResponse = await axios.get(`${backend}/api/cart/mycart`, {
            params: { username: user },
          });

          if (cartResponse.data && cartResponse.data.length > 0) {
            setCart(cartResponse.data);
            console.log(cartResponse.data);
          }
        }
      } catch (error) {
        console.error("Error fetching data:", error);
        setAnimals([]);
      }
    };

    fetchData();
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
    setOpenCart((prevState) => !prevState);
  };

  const handleAddAnimal = (animal) => {
    const uniqueId = animal.id || animal.species;
    const animalWithId = {
      ...animal,
      id: uniqueId,
    };

    setCart((prevCart) => {
      const existingItem = prevCart.find((item) => item.id === uniqueId);
      if (existingItem) {
        return prevCart.map((item) =>
          item.id === uniqueId
            ? { ...item, quantity: item.quantity + 1 }
            : item,
        );
      } else {
        return [...prevCart, { ...animalWithId, quantity: 1 }];
      }
    });
  };

  const handleUpdateQuantity = (animalId, newQuantity) => {
    if (newQuantity < 1) return;
    setCart((prevCart) =>
      prevCart.map((item) =>
        item.id === animalId ? { ...item, quantity: newQuantity } : item,
      ),
    );
  };

  const handleRemoveItem = (animalId) => {
    setCart((prevCart) => prevCart.filter((item) => item.id !== animalId));
  };

  const handleFilterSelect = (option) => {
    if (!option || !option.value) return;

    const dataToShow = animals.length > 0 ? animals : exampleAnimals;

    if (option.value === "price-asc") {
      dataToShow.sort((a, b) => parsePrice(a.price) - parsePrice(b.price));
    } else if (option.value === "price-desc") {
      dataToShow.sort((a, b) => parsePrice(b.price) - parsePrice(a.price));
    } else if (option.value === "name-asc") {
      dataToShow.sort((a, b) =>
        (a.species || "").localeCompare(b.species || ""),
      );
      useEffect(() => {
        const handleClickOutside = (event) => {
          if (
            dropdownRef.current &&
            !dropdownRef.current.contains(event.target)
          ) {
            setOpenCart(false);
            closedByOutsideRef.current = true;
          }
        };

        document.addEventListener("mousedown", handleClickOutside);
        return () =>
          document.removeEventListener("mousedown", handleClickOutside);
      }, []);
      const handleCart = () => {
        if (closedByOutsideRef.current) {
          closedByOutsideRef.current = false;
          return;
        }
        setOpenCart((prevState) => !prevState);
      };
    } else if (option.value === "name-desc") {
      dataToShow.sort((a, b) =>
        (b.species || "").localeCompare(a.species || ""),
      );
    } else if (option.value === "diet") {
      dataToShow.sort((a, b) => (a.diet || "").localeCompare(b.diet || ""));
    }
    setAnimals([...dataToShow]);
  };

  const dataToShow = animals.length > 0 ? animals : exampleAnimals;

  const filtered = dataToShow.filter((a) => {
    if (!search) return true;
    return a.species && a.species.toLowerCase().includes(search.toLowerCase());
  });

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
            placeholder="Search..."
          />
        </div>

        <Dropdown options={filterOptions} onSelect={handleFilterSelect} />

        <button onClick={handleCart} className="cartButton">
          <ShoppingCart size={24} />
          {cart.length > 0 && <span className="cartBadge">{cart.length}</span>}
        </button>
        {openCart && (
          <div
            style={{ position: "absolute", right: "0", top: "0" }}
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
