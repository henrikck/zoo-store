import "../styles/LoginPage.css";
import React, { useState, useEffect } from "react";
import { useNavigate } from "react-router";

export default function login() {
  const navigate = useNavigate();

  const handleSubmit = (e) => {
    e.preventDefault();

    const username = e.target.elements.username.value.trim();
    if (!username) return; // kan ikke være tom

    localStorage.setItem("user", username); // mark logged in
    navigate("/shop");
  };

  return (

    
    <div id="loginElements">
      <h1>Login</h1>
      <form id="loginForm" onSubmit={handleSubmit}>
        <input
          id="loginInput"
          name="username"
          type="text"
          placeholder="username"
        />
        <button id="loginButton" type="submit">
          Submit
        </button>

      </form>
    </div>
  );
}
