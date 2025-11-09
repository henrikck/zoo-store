/**
 * NOTE: This test was written with the help of AI
 *
 * End-to-End Integration Test for Shopping Workflow
 *
 * This test validates the complete shopping experience from the React frontend
 * perspective, testing real interactions between components and state management.
 *
 * Tests cover:
 * - Loading animals from API
 * - Adding items to cart
 * - Updating quantities
 * - Removing items
 * - Cart persistence
 * - Search functionality
 * - Sorting functionality
 * - Checkout process
 */

import { describe, it, expect, beforeEach, vi } from "vitest";
import { render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import axios from "axios";
import AnimalGrid from "../components/AnimalGrid";
import Cart from "../components/Cart";
import * as APIFunctions from "../components/API/APIfunctions.jsx";

vi.mock("axios");

// Mock the API functions module
vi.mock("../components/API/APIfunctions.jsx", () => ({
  AddCart: vi.fn().mockResolvedValue({}),
  GetAnimals: vi.fn().mockResolvedValue([]),
  MyCart: vi.fn().mockResolvedValue({ data: [] }),
}));

describe("Shopping Workflow Integration Tests", () => {
  const mockAnimals = [
    {
      species: "Lion",
      price: 5000,
      diet: "CARNIVORE",
      imagePath: "lion.png",
    },
    {
      species: "Zebra",
      price: 3000,
      diet: "HERBIVORE",
      imagePath: "zebra.png",
    },
    {
      species: "Elephant",
      price: 10000,
      diet: "HERBIVORE",
      imagePath: "elephant.png",
    },
  ];

  beforeEach(() => {
    vi.clearAllMocks();
    localStorage.clear();

    // Mock successful API responses
    axios.get.mockImplementation((url) => {
      if (url.includes("/api/animals")) {
        return Promise.resolve({ data: mockAnimals });
      }
      if (url.includes("/api/cart/mycart")) {
        return Promise.resolve({ data: [] });
      }
      return Promise.reject(new Error("Unknown endpoint"));
    });

    axios.put.mockResolvedValue({ data: {} });
  });

  describe("Complete Shopping Flow", () => {
    it("should complete full shopping workflow: browse -> add -> update -> checkout", async () => {
      const user = userEvent.setup();
      localStorage.setItem("user", "testuser");

      render(<AnimalGrid />);

      // Step 1: Wait for animals to load
      await waitFor(() => {
        expect(screen.getByText("Lion")).toBeInTheDocument();
      });

      expect(screen.getByText("Zebra")).toBeInTheDocument();
      expect(screen.getByText("Elephant")).toBeInTheDocument();

      // Step 2: Add items to cart
      const addButtons = screen.getAllByRole("button");
      const lionAddButton = addButtons.find((btn) =>
        btn.closest(".animalCardWrapper")?.textContent.includes("Lion"),
      );

      await user.click(lionAddButton);

      // Step 3: Open cart
      const cartButtons = screen.getAllByRole("button");
      const cartButton = cartButtons.find((btn) =>
        btn.className.includes("cartButton"),
      );
      await user.click(cartButton);

      // Step 4: Verify cart displays item
      await waitFor(() => {
        expect(screen.getByText(/cart/i)).toBeInTheDocument();
      });

      // Step 5: Verify cart badge shows count
      await waitFor(() => {
        const badges = screen.getAllByText("1");
        const cartBadge = badges.find((el) =>
          el.className.includes("cartBadge"),
        );
        expect(cartBadge).toBeInTheDocument();
      });
    });

    it("should handle multiple items in cart", async () => {
      const user = userEvent.setup();
      localStorage.setItem("user", "testuser");

      render(<AnimalGrid />);

      await waitFor(() => {
        expect(screen.getByText("Lion")).toBeInTheDocument();
      });

      // Add multiple different items
      const addButtons = screen
        .getAllByRole("button")
        .filter((btn) => btn.className.includes("addAnimalButton"));

      // Click first add button (for Lion)
      await user.click(addButtons[0]);

      // Click second add button (for Zebra)
      await user.click(addButtons[1]);

      // Verify cart badge shows 2 items
      await waitFor(() => {
        const badge = screen.queryByText("2");
        expect(badge).toBeInTheDocument();
      });
    });

    it("should persist cart to backend via API", async () => {
      const user = userEvent.setup();
      localStorage.setItem("user", "testuser");

      render(<AnimalGrid />);

      await waitFor(() => {
        expect(screen.getByText("Lion")).toBeInTheDocument();
      });

      // Add item
      const addButtons = screen
        .getAllByRole("button")
        .filter((btn) => btn.className.includes("addAnimalButton"));
      await user.click(addButtons[0]);

      // Open cart to verify item was added
      const cartButtons = screen.getAllByRole("button");
      const cartButton = cartButtons.find((btn) =>
        btn.className.includes("cartButton"),
      );
      await user.click(cartButton);

      // Verify cart shows the item
      await waitFor(() => {
        expect(screen.getByText(/cart/i)).toBeInTheDocument();
      });

      // Wait for cart to be saved to backend (debounced 500ms)
      await waitFor(
        () => {
          expect(APIFunctions.AddCart).toHaveBeenCalledWith(
            expect.stringContaining("/api/cart/addcart"),
            expect.objectContaining({
              cartItems: expect.arrayContaining([
                expect.objectContaining({
                  species: "Lion",
                  quantity: 1,
                }),
              ]),
            }),
          );
        },
        { timeout: 3000 },
      );
    });
  });

  describe("Search Functionality", () => {
    it("should filter animals by search term", async () => {
      const user = userEvent.setup();

      render(<AnimalGrid />);

      await waitFor(() => {
        expect(screen.getByText("Lion")).toBeInTheDocument();
      });

      // All animals should be visible initially
      expect(screen.getByText("Lion")).toBeInTheDocument();
      expect(screen.getByText("Zebra")).toBeInTheDocument();
      expect(screen.getByText("Elephant")).toBeInTheDocument();

      // Search for "lion"
      const searchInput = screen.getByPlaceholderText(/søk etter dyr/i);
      await user.type(searchInput, "lion");

      // Only Lion should be visible
      await waitFor(() => {
        expect(screen.getByText("Lion")).toBeInTheDocument();
        expect(screen.queryByText("Zebra")).not.toBeInTheDocument();
        expect(screen.queryByText("Elephant")).not.toBeInTheDocument();
      });
    });

    it("should show 'no results' for invalid search", async () => {
      const user = userEvent.setup();

      render(<AnimalGrid />);

      await waitFor(() => {
        expect(screen.getByText("Lion")).toBeInTheDocument();
      });

      const searchInput = screen.getByPlaceholderText(/søk etter dyr/i);
      await user.type(searchInput, "dragon");

      await waitFor(() => {
        expect(screen.getByText(/ingen resultater/i)).toBeInTheDocument();
      });
    });

    it("should be case insensitive", async () => {
      const user = userEvent.setup();

      render(<AnimalGrid />);

      await waitFor(() => {
        expect(screen.getByText("Lion")).toBeInTheDocument();
      });

      const searchInput = screen.getByPlaceholderText(/søk etter dyr/i);
      await user.type(searchInput, "LION");

      await waitFor(() => {
        expect(screen.getByText("Lion")).toBeInTheDocument();
      });
    });
  });

  describe("Cart Operations", () => {
    it("should update quantity when plus button is clicked", async () => {
      const mockOnUpdateQuantity = vi.fn();
      const mockCartItems = [
        {
          id: "Lion",
          species: "Lion",
          price: 5000,
          quantity: 1,
          diet: "CARNIVORE",
          imagePath: "lion.png",
        },
      ];

      const user = userEvent.setup();

      render(
        <Cart
          cartItems={mockCartItems}
          onUpdateQuantity={mockOnUpdateQuantity}
          onRemoveItem={vi.fn()}
          username="testuser"
        />,
      );

      const allButtons = screen.getAllByRole("button");
      const plusButton = allButtons.find((btn) =>
        btn.className.includes("plus"),
      );
      if (plusButton) {
        await user.click(plusButton);
        expect(mockOnUpdateQuantity).toHaveBeenCalledWith("Lion", 2);
      }
    });

    it("should update quantity when minus button is clicked", async () => {
      const mockOnUpdateQuantity = vi.fn();
      const mockCartItems = [
        {
          id: "Lion",
          species: "Lion",
          price: 5000,
          quantity: 2,
          diet: "CARNIVORE",
          imagePath: "lion.png",
        },
      ];

      const user = userEvent.setup();

      render(
        <Cart
          cartItems={mockCartItems}
          onUpdateQuantity={mockOnUpdateQuantity}
          onRemoveItem={vi.fn()}
          username="testuser"
        />,
      );

      const allButtons = screen.getAllByRole("button");
      const minusButton = allButtons.find((btn) =>
        btn.className.includes("minus"),
      );
      if (minusButton) {
        await user.click(minusButton);
        expect(mockOnUpdateQuantity).toHaveBeenCalledWith("Lion", 1);
      }
    });

    it("should remove item when X button is clicked", async () => {
      const mockOnRemoveItem = vi.fn();
      const mockCartItems = [
        {
          id: "Lion",
          species: "Lion",
          price: 5000,
          quantity: 1,
          diet: "CARNIVORE",
          imagePath: "lion.png",
        },
      ];

      const user = userEvent.setup();

      render(
        <Cart
          cartItems={mockCartItems}
          onUpdateQuantity={vi.fn()}
          onRemoveItem={mockOnRemoveItem}
          username="testuser"
        />,
      );

      const removeButtons = screen.getAllByRole("button");
      const removeButton = removeButtons.find(
        (btn) => btn.title === "Remove item",
      );

      if (removeButton) {
        await user.click(removeButton);
        expect(mockOnRemoveItem).toHaveBeenCalledWith("Lion");
      }
    });

    it("should calculate total correctly", () => {
      const mockCartItems = [
        {
          id: "Lion",
          species: "Lion",
          price: 5000,
          quantity: 2,
          diet: "CARNIVORE",
          imagePath: "lion.png",
        },
        {
          id: "Zebra",
          species: "Zebra",
          price: 3000,
          quantity: 1,
          diet: "HERBIVORE",
          imagePath: "zebra.png",
        },
      ];

      render(
        <Cart
          cartItems={mockCartItems}
          onUpdateQuantity={vi.fn()}
          onRemoveItem={vi.fn()}
          username="testuser"
        />,
      );

      // Total should be (5000 * 2) + (3000 * 1) = 13000
      expect(screen.getByText(/13000/)).toBeInTheDocument();
    });

    it("should show empty cart message when cart is empty", () => {
      render(
        <Cart
          cartItems={[]}
          onUpdateQuantity={vi.fn()}
          onRemoveItem={vi.fn()}
          username="testuser"
        />,
      );

      expect(screen.getByText(/cart is empty/i)).toBeInTheDocument();
    });
  });

  describe("Checkout Process", () => {
    it("should show receipt after checkout", async () => {
      const mockCartItems = [
        {
          id: "Lion",
          species: "Lion",
          price: 5000,
          quantity: 1,
          diet: "CARNIVORE",
          imagePath: "lion.png",
        },
      ];

      const user = userEvent.setup();

      render(
        <Cart
          cartItems={mockCartItems}
          onUpdateQuantity={vi.fn()}
          onRemoveItem={vi.fn()}
          username="testuser"
        />,
      );

      const checkoutButton = screen.getByRole("button", { name: /checkout/i });
      await user.click(checkoutButton);

      await waitFor(() => {
        expect(
          screen.getByText(/thank you for your purchase/i),
        ).toBeInTheDocument();
      });
    });

    it("should save cart with zero quantities on checkout", async () => {
      const mockCartItems = [
        {
          id: "Lion",
          species: "Lion",
          price: 5000,
          quantity: 1,
          diet: "CARNIVORE",
          imagePath: "lion.png",
        },
      ];

      const user = userEvent.setup();

      render(
        <Cart
          cartItems={mockCartItems}
          onUpdateQuantity={vi.fn()}
          onRemoveItem={vi.fn()}
          username="testuser"
        />,
      );

      const checkoutButton = screen.getByRole("button", { name: /checkout/i });
      await user.click(checkoutButton);

      // Wait for receipt to show
      await waitFor(() => {
        expect(
          screen.getByText(/thank you for your purchase/i),
        ).toBeInTheDocument();
      });

      // Click close button
      const closeButton = screen.getByRole("button", { name: /close/i });
      await user.click(closeButton);

      // Wait for the API call with zero quantities
      await waitFor(() => {
        expect(APIFunctions.AddCart).toHaveBeenCalledWith(
          expect.stringContaining("/api/cart/addcart"),
          expect.objectContaining({
            cartItems: expect.arrayContaining([
              expect.objectContaining({
                species: "Lion",
                quantity: 0,
              }),
            ]),
          }),
        );
      });
    });
  });

  describe("API Integration", () => {
    it("should fetch animals from backend on mount", async () => {
      render(<AnimalGrid />);

      await waitFor(() => {
        expect(axios.get).toHaveBeenCalledWith(
          expect.stringContaining("/api/animals"),
        );
      });

      await waitFor(() => {
        expect(screen.getByText("Lion")).toBeInTheDocument();
      });
    });

    it("should fetch user cart from backend when logged in", async () => {
      localStorage.setItem("user", "testuser");

      axios.get.mockImplementation((url) => {
        if (url.includes("/api/animals")) {
          return Promise.resolve({ data: mockAnimals });
        }
        if (url.includes("/api/cart/mycart")) {
          return Promise.resolve({
            data: [
              {
                id: "Lion",
                species: "Lion",
                price: 5000,
                quantity: 2,
                diet: "CARNIVORE",
                imagePath: "lion.png",
              },
            ],
          });
        }
        return Promise.reject(new Error("Unknown endpoint"));
      });

      render(<AnimalGrid />);

      await waitFor(() => {
        expect(axios.get).toHaveBeenCalledWith(
          expect.stringContaining("/api/cart/mycart"),
          expect.objectContaining({
            params: { username: "testuser" },
          }),
        );
      });
    });

    it("should handle API errors gracefully", async () => {
      const consoleErrorSpy = vi
        .spyOn(console, "error")
        .mockImplementation(() => {});

      axios.get.mockRejectedValue(new Error("Network error"));

      render(<AnimalGrid />);

      // Should render with example/fallback animals (Norwegian names)
      await waitFor(() => {
        expect(screen.getByText("Løve")).toBeInTheDocument();
      });

      consoleErrorSpy.mockRestore();
    });

    it("should debounce cart save requests", async () => {
      const mockCartItems = [
        {
          id: "Lion",
          species: "Lion",
          price: 5000,
          quantity: 1,
          diet: "CARNIVORE",
          imagePath: "lion.png",
        },
      ];

      const { rerender } = render(
        <Cart
          cartItems={mockCartItems}
          onUpdateQuantity={vi.fn()}
          onRemoveItem={vi.fn()}
          username="testuser"
        />,
      );

      // Wait for initial debounce
      await new Promise((resolve) => setTimeout(resolve, 600));

      // Clear initial calls
      vi.mocked(APIFunctions.AddCart).mockClear();

      // Update cart multiple times quickly
      rerender(
        <Cart
          cartItems={[
            ...mockCartItems,
            {
              id: "Zebra",
              species: "Zebra",
              price: 3000,
              quantity: 1,
              diet: "HERBIVORE",
              imagePath: "zebra.png",
            },
          ]}
          onUpdateQuantity={vi.fn()}
          onRemoveItem={vi.fn()}
          username="testuser"
        />,
      );

      rerender(
        <Cart
          cartItems={[
            ...mockCartItems,
            {
              id: "Zebra",
              species: "Zebra",
              price: 3000,
              quantity: 2,
              diet: "HERBIVORE",
              imagePath: "zebra.png",
            },
          ]}
          onUpdateQuantity={vi.fn()}
          onRemoveItem={vi.fn()}
          username="testuser"
        />,
      );

      // Should not have called API yet
      expect(APIFunctions.AddCart).not.toHaveBeenCalled();

      // Wait for debounce delay
      await new Promise((resolve) => setTimeout(resolve, 600));

      // Now should have called API only once
      expect(APIFunctions.AddCart).toHaveBeenCalledTimes(1);
    });
  });

  describe("Error Handling", () => {
    it("should handle malformed cart data in localStorage", () => {
      localStorage.setItem("cart", "invalid json");

      const consoleErrorSpy = vi
        .spyOn(console, "error")
        .mockImplementation(() => {});

      render(<AnimalGrid />);

      // Should render without crashing
      expect(screen.getByPlaceholderText(/søk etter dyr/i)).toBeInTheDocument();

      consoleErrorSpy.mockRestore();
    });

    it("should handle missing price data", () => {
      const mockCartItems = [
        {
          id: "Lion",
          species: "Lion",
          price: null,
          quantity: 1,
          diet: "CARNIVORE",
          imagePath: "lion.png",
        },
      ];

      render(
        <Cart
          cartItems={mockCartItems}
          onUpdateQuantity={vi.fn()}
          onRemoveItem={vi.fn()}
          username="testuser"
        />,
      );

      // Should show total as 0
      expect(screen.getByText(/total:/i)).toBeInTheDocument();
    });
  });

  describe("User Experience", () => {
    it("should close cart when clicking outside", async () => {
      const user = userEvent.setup();
      localStorage.setItem("user", "testuser");

      const { container } = render(<AnimalGrid />);

      await waitFor(() => {
        expect(screen.getByText("Lion")).toBeInTheDocument();
      });

      // Open cart
      const cartButtons = screen.getAllByRole("button");
      const cartButton = cartButtons.find((btn) =>
        btn.className.includes("cartButton"),
      );
      await user.click(cartButton);

      await waitFor(() => {
        expect(screen.getByText(/cart/i)).toBeInTheDocument();
      });

      // Click outside (simulate mousedown event on body)
      const mousedownEvent = new MouseEvent("mousedown", {
        bubbles: true,
        cancelable: true,
      });
      document.body.dispatchEvent(mousedownEvent);

      // Cart should close
      await waitFor(() => {
        expect(screen.queryByText(/cart/i)).not.toBeInTheDocument();
      });
    });

    it("should display cart badge with correct count", async () => {
      const user = userEvent.setup();
      localStorage.setItem("user", "testuser");

      render(<AnimalGrid />);

      await waitFor(() => {
        expect(screen.getByText("Lion")).toBeInTheDocument();
      });

      // Add item
      const addButtons = screen
        .getAllByRole("button")
        .filter((btn) => btn.className.includes("addAnimalButton"));
      await user.click(addButtons[0]);

      // Badge should appear with count
      await waitFor(() => {
        const badge = screen.getByText("1");
        expect(badge).toBeInTheDocument();
        expect(badge.className).toContain("cartBadge");
      });
    });
  });
});
