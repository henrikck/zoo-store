import React, { useState, useEffect, useRef } from "react";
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
import { GetAnimals, MyCart } from "./API/APIfunctions.jsx";

const backend = "http://localhost:8080";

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
  const [username, _setUsername] = useState(localStorage.getItem("user") || "");
  const [sorting, setSorting] = useState("");

  useEffect(() => {
    const handleClickOutside = (event) => {
      if (dropdownRef.current && !dropdownRef.current.contains(event.target)) {
        setOpenCart(false);
      }
    };

    document.addEventListener("mousedown", handleClickOutside);
    return () => document.removeEventListener("mousedown", handleClickOutside);
  }, []);

  useEffect(() => {
    const path = `${backend}/api/animals`;
    GetAnimals(path).then((data) => {
      setAnimals(data);
    });

    if (username) {
      const pathCart = `${backend}/api/cart/mycart`;
      MyCart(pathCart, username)
        .then((r) => {
          if (r.data && r.data.length > 0) {
            setCart(r.data);
          }
        })
        .catch((error) => {
          console.error("Error fetching cart:", error);
        });
    }
  }, [username]);

  useEffect(() => {
    const stored = localStorage.getItem("cart");
    if (stored) {
      try {
        const parsed = JSON.parse(stored);
        if (Array.isArray(parsed) && parsed.length > 0) {
          setCart(parsed);
        }
      } catch (e) {
        console.error("Failed to parse stored cart:", e);
      }
    }
  }, []);

  useEffect(() => {
    try {
      localStorage.setItem("cart", JSON.stringify(cart));
    } catch (e) {
      console.error("Failed to persist cart:", e);
    }
  }, [cart]);

  const parsePrice = (p) => {
    if (p == null) return 0;
    const digits = String(p).replace(/\D/g, "");
    return digits ? parseInt(digits, 10) : 0;
  };

  const handleCart = () => {
    setOpenCart(!openCart);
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


  const handleClearCart = () => {
    setCart([]);
  };
  
  
  const handleSort = (option) => {
    if (!option || !option.value) return;
    setSorting(option.value);

    const dataToShow = animals.length > 0 ? [...animals] : [...exampleAnimals];

    if (option.value === "price-asc") {
      dataToShow.sort((a, b) => parsePrice(a.price) - parsePrice(b.price));
      setAnimals(dataToShow);
    } else if (option.value === "price-desc") {
      dataToShow.sort((a, b) => parsePrice(b.price) - parsePrice(a.price));
      setAnimals(dataToShow);
    } else if (option.value === "name-asc") {
      dataToShow.sort((a, b) =>
        (a.species || "").localeCompare(b.species || ""),
      );
      setAnimals(dataToShow);
    } else if (option.value === "name-desc") {
      dataToShow.sort((a, b) =>
        (b.species || "").localeCompare(a.species || ""),
      );
      setAnimals(dataToShow);
    } else if (option.value === "diet") {
      dataToShow.sort((a, b) => (a.diet || "").localeCompare(b.diet || ""));
      setAnimals(dataToShow);
    }
  };

  const dataToShow = animals.length > 0 ? animals : exampleAnimals;

  const filtered = dataToShow.filter((a) => {
    if (!search) return true;
    return a.species && a.species.toLowerCase().includes(search.toLowerCase());
  });

  const rows =
    filtered.length > 0
      ? filtered.map((animal, index) => (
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
      : [
          <p key="no-results" className="noResults">
            Ingen resultater
          </p>,
        ];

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

        <Dropdown options={filterOptions} onSelect={handleSort} />

        <button onClick={handleCart} className="cartButton">
          <ShoppingCart size={24} />
          {cart.length > 0 && <span className="cartBadge">{cart.length}</span>}
        </button>

        {openCart && (
          <div ref={dropdownRef}>
            <Cart
              cartItems={cart}
              username={username}
              onUpdateQuantity={handleUpdateQuantity}
              onRemoveItem={handleRemoveItem}
              onClearCart={handleClearCart}
            />
          </div>
        )}
      </div>
      <div className="animalGrid">{rows}</div>
    </div>
  );
}

export default AnimalGrid;
