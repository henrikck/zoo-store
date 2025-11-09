// Written with some help from Claude code

import { describe, it, expect, vi, afterEach } from "vitest";
import { render, screen, fireEvent } from "@testing-library/react";
import Cart from "../Cart";

describe("Cart Component", () => {
  const mockUpdateQuantity = vi.fn();
  const mockRemoveItem = vi.fn();

  const sampleCartItems = [
    { id: "1", species: "Lion", price: "5000,-", quantity: 2 },
    { id: "2", species: "Tiger", price: "6000,-", quantity: 1 },
  ];

  afterEach(() => {
    vi.clearAllMocks();
  });

  it("renders empty cart message when no items", () => {
    render(
      <Cart
        cartItems={[]}
        onUpdateQuantity={mockUpdateQuantity}
        onRemoveItem={mockRemoveItem}
      />,
    );
    expect(screen.getByText("Cart is empty")).toBeInTheDocument();
  });

  it("renders empty cart message when cartItems is undefined", () => {
    render(
      <Cart
        onUpdateQuantity={mockUpdateQuantity}
        onRemoveItem={mockRemoveItem}
      />,
    );
    expect(screen.getByText("Cart is empty")).toBeInTheDocument();
  });

  it("renders cart title when items exist", () => {
    render(
      <Cart
        cartItems={sampleCartItems}
        onUpdateQuantity={mockUpdateQuantity}
        onRemoveItem={mockRemoveItem}
      />,
    );
    expect(screen.getByText("Cart")).toBeInTheDocument();
  });

  it("renders all cart items", () => {
    render(
      <Cart
        cartItems={sampleCartItems}
        onUpdateQuantity={mockUpdateQuantity}
        onRemoveItem={mockRemoveItem}
      />,
    );
    expect(screen.getByText("Lion")).toBeInTheDocument();
    expect(screen.getByText("Tiger")).toBeInTheDocument();
    expect(screen.getAllByText(/5000,-/).length).toBeGreaterThan(0);
    expect(screen.getAllByText(/6000,-/).length).toBeGreaterThan(0);
  });

  it("displays correct quantities", () => {
    render(
      <Cart
        cartItems={sampleCartItems}
        onUpdateQuantity={mockUpdateQuantity}
        onRemoveItem={mockRemoveItem}
      />,
    );
    const quantities = screen.getAllByText(/^[0-9]+$/);
    expect(quantities[0].textContent).toBe("2");
    expect(quantities[1].textContent).toBe("1");
  });

  it("calculates total correctly", () => {
    render(
      <Cart
        cartItems={sampleCartItems}
        onUpdateQuantity={mockUpdateQuantity}
        onRemoveItem={mockRemoveItem}
      />,
    );
    // Lion: 5000 * 2 = 10000, Tiger: 6000 * 1 = 6000, Total = 16000
    expect(screen.getByText(/Total:/)).toBeInTheDocument();
    expect(screen.getByText(/16000,-/)).toBeInTheDocument();
  });

  it("calls onUpdateQuantity when plus button clicked", () => {
    render(
      <Cart
        cartItems={sampleCartItems}
        onUpdateQuantity={mockUpdateQuantity}
        onRemoveItem={mockRemoveItem}
        username="testuser"
      />,
    );
    const allButtons = screen.getAllByRole("button");

    // Find the plus button by class name to be more reliable
    const plusButtons = allButtons.filter((btn) =>
      btn.className.includes("plus"),
    );
    fireEvent.click(plusButtons[0]);

    expect(mockUpdateQuantity).toHaveBeenCalledWith("1", 3);
  });

  it("calls onUpdateQuantity when minus button clicked", () => {
    render(
      <Cart
        cartItems={sampleCartItems}
        onUpdateQuantity={mockUpdateQuantity}
        onRemoveItem={mockRemoveItem}
        username="testuser"
      />,
    );
    const allButtons = screen.getAllByRole("button");

    // Find the minus button by class name to be more reliable
    const minusButtons = allButtons.filter((btn) =>
      btn.className.includes("minus"),
    );
    fireEvent.click(minusButtons[0]);

    expect(mockUpdateQuantity).toHaveBeenCalledWith("1", 1);
  });

  it("disables minus button when quantity is 1", () => {
    const singleQuantityItem = [
      { id: "1", species: "Lion", price: "5000,-", quantity: 1 },
    ];
    render(
      <Cart
        cartItems={singleQuantityItem}
        onUpdateQuantity={mockUpdateQuantity}
        onRemoveItem={mockRemoveItem}
      />,
    );

    const buttons = screen.getAllByRole("button");
    const minusButton = buttons.find((btn) => btn.disabled);

    expect(minusButton).toBeDefined();
    expect(minusButton).toBeDisabled();
  });

  it("calls onRemoveItem when remove button clicked", () => {
    render(
      <Cart
        cartItems={sampleCartItems}
        onUpdateQuantity={mockUpdateQuantity}
        onRemoveItem={mockRemoveItem}
      />,
    );
    const removeButtons = screen.getAllByTitle("Remove item");

    fireEvent.click(removeButtons[0]);
    expect(mockRemoveItem).toHaveBeenCalledWith("1");
  });

  it("handles price with different formats", () => {
    const itemsWithVariousPrices = [
      { id: "1", species: "Animal1", price: "5000", quantity: 1 },
      { id: "2", species: "Animal2", price: "6000,-", quantity: 1 },
      { id: "3", species: "Animal3", price: "kr 3000", quantity: 1 },
    ];

    render(
      <Cart
        cartItems={itemsWithVariousPrices}
        onUpdateQuantity={mockUpdateQuantity}
        onRemoveItem={mockRemoveItem}
      />,
    );
    // Total should be 5000 + 6000 + 3000 = 14000
    expect(screen.getByText(/14000,-/)).toBeInTheDocument();
  });

  it("handles null or undefined prices", () => {
    const itemsWithNullPrices = [
      { id: "1", species: "Animal1", price: null, quantity: 1 },
      { id: "2", species: "Animal2", price: undefined, quantity: 1 },
      { id: "3", species: "Animal3", price: "5000,-", quantity: 1 },
    ];

    render(
      <Cart
        cartItems={itemsWithNullPrices}
        onUpdateQuantity={mockUpdateQuantity}
        onRemoveItem={mockRemoveItem}
      />,
    );
    // Total should be 0 + 0 + 5000 = 5000
    const allElements = screen.getAllByText((content, element) => {
      return (
        (element?.textContent?.includes("Total:") &&
          element?.textContent?.includes("5000")) ||
        false
      );
    });
    expect(allElements.length).toBeGreaterThan(0);
  });

  it("renders remove button for each item", () => {
    render(
      <Cart
        cartItems={sampleCartItems}
        onUpdateQuantity={mockUpdateQuantity}
        onRemoveItem={mockRemoveItem}
      />,
    );
    const removeButtons = screen.getAllByTitle("Remove item");
    expect(removeButtons).toHaveLength(2);
  });

  it("calculates total with multiple quantities correctly", () => {
    const items = [
      { id: "1", species: "Animal1", price: "1000,-", quantity: 3 },
      { id: "2", species: "Animal2", price: "2000,-", quantity: 2 },
    ];

    render(
      <Cart
        cartItems={items}
        onUpdateQuantity={mockUpdateQuantity}
        onRemoveItem={mockRemoveItem}
      />,
    );
    // Total: (1000 * 3) + (2000 * 2) = 3000 + 4000 = 7000
    expect(screen.getByText(/7000,-/)).toBeInTheDocument();
  });

  it("handles empty array gracefully", () => {
    render(
      <Cart
        cartItems={[]}
        onUpdateQuantity={mockUpdateQuantity}
        onRemoveItem={mockRemoveItem}
      />,
    );
    expect(screen.getByText("Cart is empty")).toBeInTheDocument();
  });

  it("handles non-array cartItems gracefully", () => {
    render(
      <Cart
        cartItems={null}
        onUpdateQuantity={mockUpdateQuantity}
        onRemoveItem={mockRemoveItem}
      />,
    );
    expect(screen.getByText("Cart is empty")).toBeInTheDocument();
  });
});
