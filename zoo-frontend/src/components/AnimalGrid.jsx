import React, { useState, useEffect } from "react";
import axios from "axios";
import "../styles/AnimalGrid.css";
import placeholderImage from "../assets/placeholder.png";
import Dropdown from "../components/UiBlocks/Dropdown";
import {
  ArrowDown01,
  ArrowUpAZ,
  ArrowUp01,
  ArrowDownAZ,
  Search,
} from "lucide-react";

const exampleAnimals = [
  { id: "ex-1", image: placeholderImage, name: "Løve", price: "5000,-" },
  { id: "ex-2", image: placeholderImage, name: "Tiger", price: "6000,-" },
  { id: "ex-3", image: placeholderImage, name: "Bjørn", price: "4000,-" },
  { id: "ex-4", image: placeholderImage, name: "Elefant", price: "10000,-" },
  { id: "ex-5", image: placeholderImage, name: "Giraff", price: "7000,-" },
  { id: "ex-6", image: placeholderImage, name: "Zebra", price: "3000,-" },
  { id: "ex-7", image: placeholderImage, name: "Kenguru", price: "3500,-" },
  { id: "ex-8", image: placeholderImage, name: "Panda", price: "8000,-" },
];
const filterOptions = [
  { label: "Pris lav-høy", value: "price-asc", symbol: <ArrowDown01 /> },
  { label: "Pris høy-lav", value: "price-desc", symbol: <ArrowUp01 /> },
  { label: "Navn: A-Å", value: "name-asc", symbol: <ArrowDownAZ /> },
  { label: "Navn: Å-A", value: "name-desc", symbol: <ArrowUpAZ /> },
];

function AnimalCard({ imagePath, name, price }) {
  return (
    <div className="animal">
      <div className="animalTextDiv">
        <p>{name}</p>
        <p>{price}</p>
      </div>
      <img className="animalImg" src={imagePath} alt={name || "animal"} />
    </div>
  );
}

function AnimalGrid() {
  const [animals, setAnimals] = useState([]);
  const [search, setSearch] = useState("");

  useEffect(() => {
    axios
      .get("http://localhost:3001/api/animals")
      .then((response) => {
        setAnimals(response.data || []);
      })
      .catch((error) => {
        console.error(error);
        setAnimals([]);
      });
  }, []);

  const parsePrice = (p) => {
    if (p == null) return 0;
    const digits = String(p).replace(/\D/g, "");
    return digits ? parseInt(digits, 10) : 0;
  };

  const handleFilterSelect = (option) => {
    if (!option || !option.value) return;

    const dataToShow = animals.length > 0 ? animals : exampleAnimals;

    if (option.value === "price-asc") {
      dataToShow.sort((a, b) => parsePrice(a.price) - parsePrice(b.price));
    } else if (option.value === "price-desc") {
      dataToShow.sort((a, b) => parsePrice(b.price) - parsePrice(a.price));
    } else if (option.value === "name-asc") {
      dataToShow.sort((a, b) => (a.name || "").localeCompare(b.name || ""));
    } else if (option.value === "name-desc") {
      dataToShow.sort((a, b) => (b.name || "").localeCompare(a.name || ""));
    }
    setAnimals([...dataToShow]);
  };

  const dataToShow = animals.length > 0 ? animals : exampleAnimals;

  const filtered = dataToShow.filter((a) => {
    if (!search) return true;
    return a.name && a.name.toLowerCase().includes(search.toLowerCase());
  });

  const rows =
    filtered.length > 0 ? (
      filtered.map((a, idx) => (
        <AnimalCard
          key={a.id || `${a.name}-${idx}`}
          imagePath={a.image}
          name={a.name}
          price={a.price}
        />
      ))
    ) : (
      <p key="no-results" className="noResults">
        Ingen resultater
      </p>
    );

  return (
    <div>
      <div className="filterBar">
        <input
          className="search"
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          placeholder="Søk..."
        />
        <Dropdown options={filterOptions} onSelect={handleFilterSelect} />
      </div>
      <div className="animalGrid">{rows}</div>
    </div>
  );
}

export default AnimalGrid;
