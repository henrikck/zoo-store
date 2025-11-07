// Written with some help from Claude code
import { describe, it, expect, vi, beforeEach } from "vitest";
import { render, screen } from "@testing-library/react";
import { MemoryRouter } from "react-router";
import axios from "axios";
import Shop from "../Shop";

// Mock axios for AnimalGrid's API calls
vi.mock("axios");

const renderWithRouter = (component) => {
  return render(<MemoryRouter>{component}</MemoryRouter>);
};

describe("Shop Component", () => {
  beforeEach(() => {
    vi.clearAllMocks();
    localStorage.clear();
    // Mock the API call that AnimalGrid makes
    axios.get.mockResolvedValue({ data: [] });
  });

  it("renders without crashing", () => {
    renderWithRouter(<Shop />);
    // Header renders "ZOO SHOPPING CENTRE"
    expect(screen.getByText(/zoo shopping centre/i)).toBeInTheDocument();
  });

  it("renders Header component with heading", () => {
    renderWithRouter(<Shop />);
    expect(
      screen.getByRole("heading", { name: /zoo shopping centre/i }),
    ).toBeInTheDocument();
  });

  it("renders Header with logo", () => {
    renderWithRouter(<Shop />);
    const logo = screen.getByAltText(/zoo logo/i);
    expect(logo).toBeInTheDocument();
  });

  it("renders AnimalGrid component with search", () => {
    renderWithRouter(<Shop />);
    // AnimalGrid has a search input
    expect(screen.getByPlaceholderText(/søk etter dyr/i)).toBeInTheDocument();
  });

  it("renders both Header and AnimalGrid together", () => {
    renderWithRouter(<Shop />);
    const header = screen.getByRole("heading", {
      name: /zoo shopping centre/i,
    });
    const searchInput = screen.getByPlaceholderText(/søk etter dyr/i);

    expect(header).toBeInTheDocument();
    expect(searchInput).toBeInTheDocument();
  });

  it("wraps AnimalGrid in a div with card class", () => {
    const { container } = renderWithRouter(<Shop />);
    const cardDiv = container.querySelector(".card");

    expect(cardDiv).toBeInTheDocument();
  });

  it("displays logged in user from localStorage in Header", () => {
    localStorage.setItem("user", "testuser");
    renderWithRouter(<Shop />);

    const paragraph = screen.getByText((content, element) => {
      return (
        (element?.tagName === "P" &&
          element?.textContent?.includes("testuser")) ||
        false
      );
    });
    expect(paragraph).toBeInTheDocument();
  });
});
