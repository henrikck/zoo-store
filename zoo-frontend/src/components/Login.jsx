import "../styles/LoginPage.css";
import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router';


export default function login() {
    const navigate = useNavigate();

    const handleSubmit = (e) => {
        e.preventDefault();
        const username = e.target.elements.username.value;
        localStorage.setItem("user", username);  // mark logged in
        navigate("/shop");
    };

    return (
        <div>
            <h1>Login</h1>
            <form onSubmit={handleSubmit}>
                <input name="username" type="text" placeholder="username" />
                <button type="submit">Submit</button>
            </form>
        </div>
    );
}

