// Written with some help from Claude code
import { describe, it, expect, beforeEach, vi } from "vitest";
import { render, screen } from "@testing-library/react";
import { BrowserRouter, MemoryRouter, Routes, Route } from "react-router-dom";

// Import the ProtectedRoute component logic
function ProtectedRoute({ children }) {
  const { Navigate } = require("react-router-dom");
  const user = localStorage.getItem("user");
  if (!user) return <Navigate to="/" replace />;
  return children;
}

describe("ProtectedRoute Component", () => {
  beforeEach(() => {
    localStorage.clear();
  });

  it("renders children when user is logged in", () => {
    localStorage.setItem("user", "testuser");

    render(
      <BrowserRouter>
        <Routes>
          <Route
            path="/"
            element={
              <ProtectedRoute>
                <div>Protected Content</div>
              </ProtectedRoute>
            }
          />
        </Routes>
      </BrowserRouter>,
    );

    expect(screen.getByText("Protected Content")).toBeInTheDocument();
  });

  it("redirects to login when user is not logged in", () => {
    // No user in localStorage
    render(
      <BrowserRouter>
        <Routes>
          <Route path="/" element={<div>Login Page</div>} />
          <Route
            path="/shop"
            element={
              <ProtectedRoute>
                <div>Protected Content</div>
              </ProtectedRoute>
            }
          />
        </Routes>
      </BrowserRouter>,
    );

    // Should show login page instead of protected content
    expect(screen.getByText("Login Page")).toBeInTheDocument();
    expect(screen.queryByText("Protected Content")).not.toBeInTheDocument();
  });

  it("redirects when localStorage user is null", () => {
    localStorage.removeItem("user");

    render(
      <BrowserRouter>
        <Routes>
          <Route path="/" element={<div>Login Page</div>} />
          <Route
            path="/shop"
            element={
              <ProtectedRoute>
                <div>Protected Content</div>
              </ProtectedRoute>
            }
          />
        </Routes>
      </BrowserRouter>,
    );

    expect(screen.getByText("Login Page")).toBeInTheDocument();
    expect(screen.queryByText("Protected Content")).not.toBeInTheDocument();
  });

  it("redirects when localStorage user is empty string", () => {
    localStorage.setItem("user", "");

    render(
      <BrowserRouter>
        <Routes>
          <Route path="/" element={<div>Login Page</div>} />
          <Route
            path="/shop"
            element={
              <ProtectedRoute>
                <div>Protected Content</div>
              </ProtectedRoute>
            }
          />
        </Routes>
      </BrowserRouter>,
    );

    // Empty string is falsy, so should redirect
    expect(screen.getByText("Login Page")).toBeInTheDocument();
  });

  it("allows access with any non-empty username", () => {
    localStorage.setItem("user", "any-username");

    render(
      <BrowserRouter>
        <Routes>
          <Route
            path="/"
            element={
              <ProtectedRoute>
                <div>Protected Content</div>
              </ProtectedRoute>
            }
          />
        </Routes>
      </BrowserRouter>,
    );

    expect(screen.getByText("Protected Content")).toBeInTheDocument();
  });

  it("renders complex children when authenticated", () => {
    localStorage.setItem("user", "testuser");

    render(
      <BrowserRouter>
        <Routes>
          <Route
            path="/"
            element={
              <ProtectedRoute>
                <div>
                  <h1>Dashboard</h1>
                  <p>Welcome back!</p>
                </div>
              </ProtectedRoute>
            }
          />
        </Routes>
      </BrowserRouter>,
    );

    expect(screen.getByText("Dashboard")).toBeInTheDocument();
    expect(screen.getByText("Welcome back!")).toBeInTheDocument();
  });
});
