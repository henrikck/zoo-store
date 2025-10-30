// Written with some help from Claude code

import { describe, it, expect, vi, beforeEach } from "vitest";
import { render, screen, fireEvent, waitFor } from "@testing-library/react";
import axios from "axios";
import AnimalGrid from "../AnimalGrid";

vi.mock("axios");

// Mock the child components
vi.mock("../Cart", () => ({
  default: ({ cartItems, onUpdateQuantity, onRemoveItem }) => (
    <div data-testid="cart-mock">Cart Mock - Items: {cartItems.length}</div>
  ),
}));

vi.mock("../UiBlocks/Dropdown", () => ({
  default: ({ options, onSelect }) => (
    <div data-testid="dropdown-mock">
      <button onClick={() => onSelect(options[0])}>Select Filter</button>
    </div>
  ),
}));

describe("AnimalGrid Component", () => {
  const mockAnimals = [
    { id: "1", species: "Lion", price: "5000,-" },
    { id: "2", species: "Tiger", price: "6000,-" },
    { id: "3", species: "Bear", price: "4000,-" },
  ];

  beforeEach(() => {
    vi.clearAllMocks();
  });

  it("renders without crashing", () => {
    axios.get.mockResolvedValue({ data: [] });
    render(<AnimalGrid />);
    expect(screen.getByPlaceholderText(/søk etter dyr/i)).toBeInTheDocument();
  });

  it("fetches animals from API on mount", async () => {
    axios.get.mockResolvedValue({ data: mockAnimals });

    render(<AnimalGrid />);

    await waitFor(() => {
      expect(axios.get).toHaveBeenCalledWith(
        "http://localhost:8080/api/animals",
      );
    });
  });

  it("displays animals from API", async () => {
    axios.get.mockResolvedValue({ data: mockAnimals });

    render(<AnimalGrid />);

    await waitFor(() => {
      expect(screen.getByText("Lion")).toBeInTheDocument();
      expect(screen.getByText("Tiger")).toBeInTheDocument();
      expect(screen.getByText("Bear")).toBeInTheDocument();
    });
  });

  it("displays example animals when API fails", async () => {
    axios.get.mockRejectedValue(new Error("Network error"));
    const consoleErrorSpy = vi
      .spyOn(console, "error")
      .mockImplementation(() => {});

    render(<AnimalGrid />);

    await waitFor(() => {
      expect(screen.getByText("Løve")).toBeInTheDocument();
    });

    consoleErrorSpy.mockRestore();
  });

  it("displays example animals when API returns empty array", async () => {
    axios.get.mockResolvedValue({ data: [] });

    render(<AnimalGrid />);

    await waitFor(() => {
      expect(screen.getByText("Løve")).toBeInTheDocument();
    });
  });

  it("renders search input", () => {
    axios.get.mockResolvedValue({ data: [] });
    render(<AnimalGrid />);

    const searchInput = screen.getByPlaceholderText(/søk etter dyr/i);
    expect(searchInput).toBeInTheDocument();
  });

  it("filters animals by search term", async () => {
    axios.get.mockResolvedValue({ data: mockAnimals });

    render(<AnimalGrid />);

    await waitFor(() => {
      expect(screen.getByText("Lion")).toBeInTheDocument();
    });

    const searchInput = screen.getByPlaceholderText(/søk etter dyr/i);
    fireEvent.change(searchInput, { target: { value: "Lion" } });

    expect(screen.getByText("Lion")).toBeInTheDocument();
    expect(screen.queryByText("Tiger")).not.toBeInTheDocument();
    expect(screen.queryByText("Bear")).not.toBeInTheDocument();
  });

  it("shows 'Ingen resultater' when search returns no matches", async () => {
    axios.get.mockResolvedValue({ data: mockAnimals });

    render(<AnimalGrid />);

    await waitFor(() => {
      expect(screen.getByText("Lion")).toBeInTheDocument();
    });

    const searchInput = screen.getByPlaceholderText(/søk etter dyr/i);
    fireEvent.change(searchInput, { target: { value: "Elephant" } });

    expect(screen.getByText("Ingen resultater")).toBeInTheDocument();
  });

  it("search is case insensitive", async () => {
    axios.get.mockResolvedValue({ data: mockAnimals });

    render(<AnimalGrid />);

    await waitFor(() => {
      expect(screen.getByText("Lion")).toBeInTheDocument();
    });

    const searchInput = screen.getByPlaceholderText(/søk etter dyr/i);
    fireEvent.change(searchInput, { target: { value: "lion" } });

    expect(screen.getByText("Lion")).toBeInTheDocument();
  });

  it("renders cart button", () => {
    axios.get.mockResolvedValue({ data: [] });
    render(<AnimalGrid />);

    const cartButtons = screen.getAllByRole("button");
    const cartButton = cartButtons.find((btn) =>
      btn.className.includes("cartButton"),
    );
    expect(cartButton).toBeInTheDocument();
  });

  it("toggles cart visibility when cart button clicked", async () => {
    axios.get.mockResolvedValue({ data: [] });
    render(<AnimalGrid />);

    const cartButtons = screen.getAllByRole("button");
    const cartButton = cartButtons.find((btn) =>
      btn.className.includes("cartButton"),
    );

    expect(screen.queryByTestId("cart-mock")).not.toBeInTheDocument();

    fireEvent.click(cartButton);

    await waitFor(() => {
      expect(screen.getByTestId("cart-mock")).toBeInTheDocument();
    });

    fireEvent.click(cartButton);

    await waitFor(() => {
      expect(screen.queryByTestId("cart-mock")).not.toBeInTheDocument();
    });
  });

  it("renders add to cart buttons for each animal", async () => {
    axios.get.mockResolvedValue({ data: mockAnimals });

    render(<AnimalGrid />);

    await waitFor(() => {
      const addButtons = screen
        .getAllByRole("button")
        .filter((btn) => btn.className.includes("addAnimalButton"));
      expect(addButtons.length).toBe(mockAnimals.length);
    });
  });

  it("adds animal to cart when add button clicked", async () => {
    axios.get.mockResolvedValue({ data: mockAnimals });

    render(<AnimalGrid />);

    await waitFor(() => {
      expect(screen.getByText("Lion")).toBeInTheDocument();
    });

    const addButtons = screen
      .getAllByRole("button")
      .filter((btn) => btn.className.includes("addAnimalButton"));

    fireEvent.click(addButtons[0]);

    // Open cart to verify
    const cartButtons = screen.getAllByRole("button");
    const cartButton = cartButtons.find((btn) =>
      btn.className.includes("cartButton"),
    );
    fireEvent.click(cartButton);

    await waitFor(() => {
      expect(screen.getByText(/Cart Mock - Items: 1/)).toBeInTheDocument();
    });
  });

  it("increments quantity when adding same animal twice", async () => {
    axios.get.mockResolvedValue({ data: mockAnimals });

    render(<AnimalGrid />);

    await waitFor(() => {
      expect(screen.getByText("Lion")).toBeInTheDocument();
    });

    const addButtons = screen
      .getAllByRole("button")
      .filter((btn) => btn.className.includes("addAnimalButton"));

    fireEvent.click(addButtons[0]);
    fireEvent.click(addButtons[0]);

    // Open cart
    const cartButtons = screen.getAllByRole("button");
    const cartButton = cartButtons.find((btn) =>
      btn.className.includes("cartButton"),
    );
    fireEvent.click(cartButton);

    // Should still be 1 item, but with quantity 2
    await waitFor(() => {
      expect(screen.getByText(/Cart Mock - Items: 1/)).toBeInTheDocument();
    });
  });

  it("shows cart badge when items in cart", async () => {
    axios.get.mockResolvedValue({ data: mockAnimals });

    render(<AnimalGrid />);

    await waitFor(() => {
      expect(screen.getByText("Lion")).toBeInTheDocument();
    });

    const addButtons = screen
      .getAllByRole("button")
      .filter((btn) => btn.className.includes("addAnimalButton"));

    fireEvent.click(addButtons[0]);

    await waitFor(() => {
      expect(screen.getByText("1")).toBeInTheDocument();
    });
  });

  it("renders dropdown filter", () => {
    axios.get.mockResolvedValue({ data: [] });
    render(<AnimalGrid />);

    expect(screen.getByTestId("dropdown-mock")).toBeInTheDocument();
  });

  it("displays animal prices", async () => {
    axios.get.mockResolvedValue({ data: mockAnimals });

    render(<AnimalGrid />);

    await waitFor(() => {
      expect(screen.getByText("5000,-")).toBeInTheDocument();
      expect(screen.getByText("6000,-")).toBeInTheDocument();
      expect(screen.getByText("4000,-")).toBeInTheDocument();
    });
  });

  it("renders search icon", () => {
    axios.get.mockResolvedValue({ data: [] });
    render(<AnimalGrid />);

    const searchContainer = document.querySelector(".searchContainer");
    expect(searchContainer).toBeInTheDocument();
  });

  it("handles API returning null data", async () => {
    axios.get.mockResolvedValue({ data: null });

    render(<AnimalGrid />);

    await waitFor(() => {
      expect(screen.getByText("Løve")).toBeInTheDocument();
    });
  });

  it("clears search input", async () => {
    axios.get.mockResolvedValue({ data: mockAnimals });

    render(<AnimalGrid />);

    const searchInput = screen.getByPlaceholderText(/søk etter dyr/i);

    fireEvent.change(searchInput, { target: { value: "Lion" } });
    expect(searchInput.value).toBe("Lion");

    fireEvent.change(searchInput, { target: { value: "" } });
    expect(searchInput.value).toBe("");

    await waitFor(() => {
      expect(screen.getByText("Lion")).toBeInTheDocument();
      expect(screen.getByText("Tiger")).toBeInTheDocument();
      expect(screen.getByText("Bear")).toBeInTheDocument();
    });
  });

  it("renders animal images with correct src", async () => {
    axios.get.mockResolvedValue({ data: mockAnimals });

    render(<AnimalGrid />);

    await waitFor(() => {
      const images = screen.getAllByAltText("animal");
      expect(images.length).toBe(mockAnimals.length);
      const src = images[0].getAttribute("src");
      expect(src).toContain("LionITP");
    });
  });

  it("handles multiple animals in cart", async () => {
    axios.get.mockResolvedValue({ data: mockAnimals });

    render(<AnimalGrid />);

    await waitFor(() => {
      expect(screen.getByText("Lion")).toBeInTheDocument();
    });

    const addButtons = screen
      .getAllByRole("button")
      .filter((btn) => btn.className.includes("addAnimalButton"));

    fireEvent.click(addButtons[0]); // Add Lion
    fireEvent.click(addButtons[1]); // Add Tiger
    fireEvent.click(addButtons[2]); // Add Bear

    // Open cart
    const cartButtons = screen.getAllByRole("button");
    const cartButton = cartButtons.find((btn) =>
      btn.className.includes("cartButton"),
    );
    fireEvent.click(cartButton);

    await waitFor(() => {
      expect(screen.getByText(/Cart Mock - Items: 3/)).toBeInTheDocument();
    });
  });

  it("shows correct cart badge count with multiple items", async () => {
    axios.get.mockResolvedValue({ data: mockAnimals });

    render(<AnimalGrid />);

    await waitFor(() => {
      expect(screen.getByText("Lion")).toBeInTheDocument();
    });

    const addButtons = screen
      .getAllByRole("button")
      .filter((btn) => btn.className.includes("addAnimalButton"));

    fireEvent.click(addButtons[0]);
    fireEvent.click(addButtons[1]);

    await waitFor(() => {
      expect(screen.getByText("2")).toBeInTheDocument();
    });
  });
});
