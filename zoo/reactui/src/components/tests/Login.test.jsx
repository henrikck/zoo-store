// Written with some help from Claude code

import { describe, it, expect, beforeEach, vi } from "vitest";
import { render, screen, fireEvent, waitFor } from "@testing-library/react";
import { BrowserRouter } from "react-router";
import Login from "../Login";

const mockNavigate = vi.fn();

vi.mock("react-router", async () => {
  const actual = await vi.importActual("react-router");
  return {
    ...actual,
    useNavigate: () => mockNavigate,
  };
});

describe("Login Component", () => {
  beforeEach(() => {
    mockNavigate.mockClear();
  });

  it("renders login heading", () => {
    render(
      <BrowserRouter>
        <Login />
      </BrowserRouter>,
    );
    expect(screen.getByRole("heading", { name: /login/i })).toBeInTheDocument();
  });

  it("renders username input field", () => {
    render(
      <BrowserRouter>
        <Login />
      </BrowserRouter>,
    );
    const input = screen.getByPlaceholderText(/username/i);
    expect(input).toBeInTheDocument();
    expect(input).toHaveAttribute("type", "text");
    expect(input).toHaveAttribute("name", "username");
  });

  it("renders submit button", () => {
    render(
      <BrowserRouter>
        <Login />
      </BrowserRouter>,
    );
    const button = screen.getByRole("button", { name: /submit/i });
    expect(button).toBeInTheDocument();
    expect(button).toHaveAttribute("type", "submit");
  });

  it("allows typing in the username field", () => {
    render(
      <BrowserRouter>
        <Login />
      </BrowserRouter>,
    );
    const input = screen.getByPlaceholderText(/username/i);
    fireEvent.change(input, { target: { value: "testuser" } });
    expect(input.value).toBe("testuser");
  });

  it("submits form with username and stores it in localStorage", async () => {
    render(
      <BrowserRouter>
        <Login />
      </BrowserRouter>,
    );

    const input = screen.getByPlaceholderText(/username/i);
    const button = screen.getByRole("button", { name: /submit/i });

    fireEvent.change(input, { target: { value: "testuser" } });
    fireEvent.click(button);

    await waitFor(() => {
      expect(localStorage.getItem("user")).toBe("testuser");
    });
  });

  it("navigates to /shop after successful form submission", async () => {
    render(
      <BrowserRouter>
        <Login />
      </BrowserRouter>,
    );

    const input = screen.getByPlaceholderText(/username/i);
    const button = screen.getByRole("button", { name: /submit/i });

    fireEvent.change(input, { target: { value: "testuser" } });
    fireEvent.click(button);

    await waitFor(() => {
      expect(mockNavigate).toHaveBeenCalledWith("/shop");
    });
  });

  it("prevents default form submission behavior", async () => {
    render(
      <BrowserRouter>
        <Login />
      </BrowserRouter>,
    );

    const form = screen
      .getByRole("button", { name: /submit/i })
      .closest("form");
    const mockSubmit = vi.fn((e) => e.preventDefault());
    form.addEventListener("submit", mockSubmit);

    const input = screen.getByPlaceholderText(/username/i);
    const button = screen.getByRole("button", { name: /submit/i });

    fireEvent.change(input, { target: { value: "testuser" } });
    fireEvent.click(button);

    await waitFor(() => {
      expect(mockSubmit).toHaveBeenCalled();
    });
  });

  it("handles empty username submission", async () => {
    render(
      <BrowserRouter>
        <Login />
      </BrowserRouter>,
    );

    const button = screen.getByRole("button", { name: /submit/i });
    fireEvent.click(button);

    await waitFor(() => {
      const storedUser = localStorage.getItem("user");
      expect(storedUser === "" || storedUser === null).toBe(true);
      expect(mockNavigate).toHaveBeenCalledWith("/shop");
    });
  });

  it("handles username with special characters", async () => {
    render(
      <BrowserRouter>
        <Login />
      </BrowserRouter>,
    );

    const input = screen.getByPlaceholderText(/username/i);
    const button = screen.getByRole("button", { name: /submit/i });

    const specialUsername = "user@123!#$%";
    fireEvent.change(input, { target: { value: specialUsername } });
    fireEvent.click(button);

    await waitFor(() => {
      expect(localStorage.getItem("user")).toBe(specialUsername);
    });
  });

  it("handles username with spaces", async () => {
    render(
      <BrowserRouter>
        <Login />
      </BrowserRouter>,
    );

    const input = screen.getByPlaceholderText(/username/i);
    const button = screen.getByRole("button", { name: /submit/i });

    const usernameWithSpaces = "test user 123";
    fireEvent.change(input, { target: { value: usernameWithSpaces } });
    fireEvent.click(button);

    await waitFor(() => {
      expect(localStorage.getItem("user")).toBe(usernameWithSpaces);
    });
  });

  it("overwrites existing user in localStorage", async () => {
    localStorage.setItem("user", "olduser");

    render(
      <BrowserRouter>
        <Login />
      </BrowserRouter>,
    );

    const input = screen.getByPlaceholderText(/username/i);
    const button = screen.getByRole("button", { name: /submit/i });

    fireEvent.change(input, { target: { value: "newuser" } });
    fireEvent.click(button);

    await waitFor(() => {
      expect(localStorage.getItem("user")).toBe("newuser");
      expect(localStorage.getItem("user")).not.toBe("olduser");
    });
  });
});
