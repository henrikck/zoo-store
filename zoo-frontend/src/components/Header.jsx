import React from "react";
import "../styles/Header.css"
import zooLogo from "../assets/zoo-logo.png"
import {
    ShoppingCart,
} from "lucide-react";

function Header() {
    return (
        <header>
            <img width={100} src={zooLogo} alt="zoo logo" />
            <h1>ZOO SHOPPING CENTRE</h1>
            <button><ShoppingCart/></button>
        </header>
    )
}
export default Header