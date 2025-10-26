import "../styles/App.css";
import AnimalGrid from "./AnimalGrid.jsx";
import Header from "./Header.jsx";

function App() {
  return (
    <>
      <Header />
      <div className="card">
        <AnimalGrid />
      </div>
    </>
  );
}

export default App;
