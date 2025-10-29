import "../styles/App.css";
import AnimalGrid from "./AnimalGrid.jsx";
import Header from "./Header.jsx";

function Shop() {
  return (
    <>
      <Header />
      <div className="card">
        <AnimalGrid />
      </div>
    </>
  );
}

export default Shop;
