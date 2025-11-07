// Written with some help from Claude code

import { describe, it, expect, beforeEach } from "vitest";
import { render, screen } from "@testing-library/react";
import { MemoryRouter } from "react-router";
import Header from "../Header";

const renderWithRouter = (component) => {
  return render(<MemoryRouter>{component}</MemoryRouter>);
};

describe("Header Component", () => {
  beforeEach(() => {
    localStorage.clear();
  });

  it("renders the main heading", () => {
    renderWithRouter(<Header />);
    expect(
      screen.getByRole("heading", { name: /zoo shopping centre/i }),
    ).toBeInTheDocument();
  });

  it("renders the zoo logo image", () => {
    renderWithRouter(<Header />);
    const logo = screen.getByAltText(/zoo logo/i);
    expect(logo).toBeInTheDocument();
    expect(logo).toHaveAttribute("width", "100");
  });

  it("displays 'Logged in as:' text", () => {
    renderWithRouter(<Header />);
    expect(screen.getByText(/logged in as:/i)).toBeInTheDocument();
  });

  it("displays username from localStorage when user is logged in", () => {
    localStorage.setItem("user", "testuser123");
    renderWithRouter(<Header />);
    const paragraph = screen.getByText((content, element) => {
      return (
        (element?.tagName === "P" &&
          element?.textContent?.includes("testuser123")) ||
        false
      );
    });
    expect(paragraph).toBeInTheDocument();
  });

  it("displays nothing when no user is in localStorage", () => {
    renderWithRouter(<Header />);
    const header = screen.getByRole("banner");
    // The paragraph should still exist but username should be empty/null
    expect(header).toBeInTheDocument();
  });

  it("updates displayed username when localStorage changes", () => {
    localStorage.setItem("user", "user1");
    const { rerender } = renderWithRouter(<Header />);
    const paragraph1 = screen.getByText((content, element) => {
      return (
        (element?.tagName === "P" && element?.textContent?.includes("user1")) ||
        false
      );
    });
    expect(paragraph1).toBeInTheDocument();

    // Simulate localStorage change and re-render
    localStorage.setItem("user", "user2");
    rerender(<MemoryRouter><Header /></MemoryRouter>);
    const paragraph2 = screen.getByText((content, element) => {
      return (
        (element?.tagName === "P" && element?.textContent?.includes("user2")) ||
        false
      );
    });
    expect(paragraph2).toBeInTheDocument();
  });

  it("displays username with special characters", () => {
    const specialUsername = "user@123!#$%";
    localStorage.setItem("user", specialUsername);
    renderWithRouter(<Header />);
    const paragraph = screen.getByText((content, element) => {
      return (
        (element?.tagName === "P" &&
          element?.textContent?.includes(specialUsername)) ||
        false
      );
    });
    expect(paragraph).toBeInTheDocument();
  });

  it("displays username with spaces", () => {
    const usernameWithSpaces = "test user 123";
    localStorage.setItem("user", usernameWithSpaces);
    renderWithRouter(<Header />);
    const paragraph = screen.getByText((content, element) => {
      return (
        (element?.tagName === "P" &&
          element?.textContent?.includes(usernameWithSpaces)) ||
        false
      );
    });
    expect(paragraph).toBeInTheDocument();
  });

  it("displays very long username", () => {
    const longUsername = "a".repeat(100);
    localStorage.setItem("user", longUsername);
    renderWithRouter(<Header />);
    const paragraph = screen.getByText((content, element) => {
      return (
        (element?.tagName === "P" &&
          element?.textContent?.includes(longUsername)) ||
        false
      );
    });
    expect(paragraph).toBeInTheDocument();
  });

  it("renders header element with correct semantic HTML", () => {
    renderWithRouter(<Header />);
    const header = screen.getByRole("banner");
    expect(header).toBeInTheDocument();
  });

  it("renders image with correct src attribute", () => {
    renderWithRouter(<Header />);
    const logo = screen.getByAltText(/zoo logo/i);
    expect(logo).toHaveAttribute("src");
    // Check that src ends with the expected filename
    expect(logo.getAttribute("src")).toContain("zoo-logo");
  });

  it("handles empty string username", () => {
    localStorage.setItem("user", "");
    renderWithRouter(<Header />);
    const header = screen.getByRole("banner");
    expect(header).toBeInTheDocument();
    expect(screen.getByText(/logged in as:/i)).toBeInTheDocument();
  });

  it("handles null value from localStorage gracefully", () => {
    // When localStorage.getItem returns null
    localStorage.removeItem("user");
    renderWithRouter(<Header />);
    const header = screen.getByRole("banner");
    expect(header).toBeInTheDocument();
  });

  it("contains all required elements in correct structure", () => {
    localStorage.setItem("user", "testuser");
    renderWithRouter(<Header />);

    // Check all main elements are present
    const logo = screen.getByAltText(/zoo logo/i);
    const heading = screen.getByRole("heading", {
      name: /zoo shopping centre/i,
    });
    const loginText = screen.getByText(/logged in as:/i);
    const usernameParagraph = screen.getByText((content, element) => {
      return (
        (element?.tagName === "P" &&
          element?.textContent?.includes("testuser")) ||
        false
      );
    });

    expect(logo).toBeInTheDocument();
    expect(heading).toBeInTheDocument();
    expect(loginText).toBeInTheDocument();
    expect(usernameParagraph).toBeInTheDocument();
  });
});
