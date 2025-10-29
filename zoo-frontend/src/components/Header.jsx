import React from "react";
import "../styles/Header.css"
import zooLogo from "../assets/zoo-logo.png"
import { useNavigate } from 'react-router';

function Header() {

    const navigate = useNavigate();

    const handleLogout = (e) => {
        e.preventDefault();
        localStorage.removeItem("user") // Delete user from localstorage
        navigate("/");
    };

    return (
        <header>
            <img width={100} src={zooLogo} alt="zoo logo" />
            <h1>ZOO SHOPPING CENTRE</h1>
            <div className="profile-section">
                <p>Logged in as:<br/>{localStorage.getItem("user")}</p>
                <button onClick={handleLogout}>Logout</button>
            </div>
        </header>
    )
}
export default Header