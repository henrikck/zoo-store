import { describe, it, expect, vi, beforeEach } from "vitest";
import { render, screen, fireEvent, waitFor } from "@testing-library/react";
import Dropdown from "../Dropdown";

describe("Dropdown Component", () => {
  const mockOptions = [
    { label: "Option 1", value: "opt1", symbol: <span>🔹</span> },
    { label: "Option 2", value: "opt2", symbol: <span>🔸</span> },
    { label: "Option 3", value: "opt3", symbol: <span>⭐</span> },
  ];

  const mockOnSelect = vi.fn();

  beforeEach(() => {
    vi.clearAllMocks();
  });

  it("renders with default placeholder text", () => {
    render(<Dropdown options={mockOptions} onSelect={mockOnSelect} />);
    expect(screen.getByText("Velg sortering...")).toBeInTheDocument();
  });

  it("renders toggle button", () => {
    render(<Dropdown options={mockOptions} onSelect={mockOnSelect} />);
    const button = screen.getByRole("button");
    expect(button).toBeInTheDocument();
  });

  it("does not show dropdown menu initially", () => {
    render(<Dropdown options={mockOptions} onSelect={mockOnSelect} />);
    expect(screen.queryByText("Option 1")).not.toBeInTheDocument();
  });

  it("opens dropdown menu when toggle button clicked", () => {
    render(<Dropdown options={mockOptions} onSelect={mockOnSelect} />);
    const toggleButton = screen.getByRole("button");

    fireEvent.click(toggleButton);

    expect(screen.getByText("Option 1")).toBeInTheDocument();
    expect(screen.getByText("Option 2")).toBeInTheDocument();
    expect(screen.getByText("Option 3")).toBeInTheDocument();
  });

  it("closes dropdown menu when toggle button clicked again", () => {
    render(<Dropdown options={mockOptions} onSelect={mockOnSelect} />);
    const toggleButton = screen.getByRole("button");

    fireEvent.click(toggleButton); // Open
    expect(screen.getByText("Option 1")).toBeInTheDocument();

    fireEvent.click(toggleButton); // Close
    expect(screen.queryByText("Option 1")).not.toBeInTheDocument();
  });

  it("calls onSelect when an option is clicked", () => {
    render(<Dropdown options={mockOptions} onSelect={mockOnSelect} />);
    const toggleButton = screen.getByRole("button");

    fireEvent.click(toggleButton);

    const option1 = screen.getByText("Option 1");
    fireEvent.click(option1);

    expect(mockOnSelect).toHaveBeenCalledWith(mockOptions[0]);
  });

  it("updates selected value display after selection", () => {
    render(<Dropdown options={mockOptions} onSelect={mockOnSelect} />);
    const toggleButton = screen.getByRole("button");

    fireEvent.click(toggleButton);
    fireEvent.click(screen.getByText("Option 2"));

    expect(screen.getByText("Option 2")).toBeInTheDocument();
  });

  it("closes dropdown after selecting an option", () => {
    render(<Dropdown options={mockOptions} onSelect={mockOnSelect} />);

    fireEvent.click(screen.getByRole("button"));
    const option1Button = screen.getAllByText("Option 1")[0].closest("button");
    fireEvent.click(option1Button);

    // Menu should be closed, so only one "Option 1" should exist (in the selected display)
    const option1Elements = screen.queryAllByText("Option 1");
    expect(option1Elements.length).toBe(1);
  });

  it("closes dropdown when clicking outside", async () => {
    render(<Dropdown options={mockOptions} onSelect={mockOnSelect} />);

    fireEvent.click(screen.getByRole("button"));
    expect(screen.getByText("Option 1")).toBeInTheDocument();

    // Simulate clicking outside
    fireEvent.mouseDown(document.body);

    await waitFor(() => {
      expect(screen.queryByText("Option 1")).not.toBeInTheDocument();
    });
  });

  it("renders all options in dropdown menu", () => {
    render(<Dropdown options={mockOptions} onSelect={mockOnSelect} />);

    fireEvent.click(screen.getByRole("button"));

    mockOptions.forEach((option) => {
      expect(screen.getByText(option.label)).toBeInTheDocument();
    });
  });

  it("renders symbols for each option", () => {
    const optionsWithText = [
      {
        label: "Sort A-Z",
        value: "asc",
        symbol: <span data-testid="icon-asc">↑</span>,
      },
      {
        label: "Sort Z-A",
        value: "desc",
        symbol: <span data-testid="icon-desc">↓</span>,
      },
    ];

    render(<Dropdown options={optionsWithText} onSelect={mockOnSelect} />);

    fireEvent.click(screen.getByRole("button"));

    expect(screen.getByTestId("icon-asc")).toBeInTheDocument();
    expect(screen.getByTestId("icon-desc")).toBeInTheDocument();
  });

  it("handles empty options array", () => {
    render(<Dropdown options={[]} onSelect={mockOnSelect} />);

    fireEvent.click(screen.getByRole("button"));

    // Should not crash, menu should be empty
    expect(
      screen.queryByRole("button", { name: /Option/ }),
    ).not.toBeInTheDocument();
  });

  it("works without onSelect callback", () => {
    render(<Dropdown options={mockOptions} />);

    fireEvent.click(screen.getByRole("button"));
    const option = screen.getByText("Option 1");

    expect(() => fireEvent.click(option)).not.toThrow();
  });

  it("displays selected option symbol", () => {
    const optionsWithTestId = [
      {
        label: "Test Option",
        value: "test",
        symbol: <span data-testid="test-symbol">★</span>,
      },
    ];

    render(<Dropdown options={optionsWithTestId} onSelect={mockOnSelect} />);

    fireEvent.click(screen.getByRole("button"));
    fireEvent.click(screen.getByText("Test Option"));

    // Symbol should appear in the selected display
    expect(screen.getByTestId("test-symbol")).toBeInTheDocument();
  });

  it("handles rapid open/close toggling", () => {
    render(<Dropdown options={mockOptions} onSelect={mockOnSelect} />);
    const button = screen.getByRole("button");

    fireEvent.click(button);
    fireEvent.click(button);
    fireEvent.click(button);

    expect(screen.getByText("Option 1")).toBeInTheDocument();
  });

  it("maintains selection state after reopening", () => {
    render(<Dropdown options={mockOptions} onSelect={mockOnSelect} />);

    fireEvent.click(screen.getByRole("button"));
    fireEvent.click(screen.getByText("Option 2"));

    // Reopen dropdown
    fireEvent.click(screen.getByRole("button"));

    // Option 2 should still be displayed as selected
    expect(screen.getAllByText("Option 2").length).toBeGreaterThan(0);
  });

  it("calls onSelect with correct option object", () => {
    render(<Dropdown options={mockOptions} onSelect={mockOnSelect} />);

    fireEvent.click(screen.getByRole("button"));
    fireEvent.click(screen.getByText("Option 3"));

    expect(mockOnSelect).toHaveBeenCalledWith(mockOptions[2]);
    expect(mockOnSelect).toHaveBeenCalledWith(
      expect.objectContaining({
        label: "Option 3",
        value: "opt3",
      }),
    );
  });
});
