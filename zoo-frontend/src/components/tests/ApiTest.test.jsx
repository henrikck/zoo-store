// Written with some help from Claude code

import { describe, it, expect, vi, beforeEach } from "vitest";
import { render, screen, waitFor } from "@testing-library/react";
import axios from "axios";
import ApiTest from "../ApiTest";

vi.mock("axios");

describe("ApiTest Component", () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  it("renders without crashing", () => {
    axios.get.mockResolvedValue({ data: "Hello from API" });
    render(<ApiTest />);
    expect(screen.getByRole("heading")).toBeInTheDocument();
  });

  it("displays loading state initially", () => {
    axios.get.mockImplementation(() => new Promise(() => {})); // Never resolves
    render(<ApiTest />);
    const heading = screen.getByRole("heading");
    expect(heading.textContent).toBe("");
  });

  it("fetches data from API on mount", async () => {
    axios.get.mockResolvedValue({ data: "Hello from API" });
    render(<ApiTest />);

    await waitFor(() => {
      expect(axios.get).toHaveBeenCalledWith("http://localhost:8080/api/hello");
    });
  });

  it("displays API response data", async () => {
    const mockResponse = "Hello from backend!";
    axios.get.mockResolvedValue({ data: mockResponse });

    render(<ApiTest />);

    await waitFor(() => {
      expect(screen.getByText(mockResponse)).toBeInTheDocument();
    });
  });

  it("handles API success response", async () => {
    axios.get.mockResolvedValue({ data: "Test message" });

    render(<ApiTest />);

    await waitFor(() => {
      const heading = screen.getByRole("heading");
      expect(heading.textContent).toBe("Test message");
    });
  });

  it("handles API error gracefully", async () => {
    const consoleErrorSpy = vi
      .spyOn(console, "error")
      .mockImplementation(() => {});
    axios.get.mockRejectedValue(new Error("Network error"));

    render(<ApiTest />);

    await waitFor(() => {
      expect(consoleErrorSpy).toHaveBeenCalled();
    });

    consoleErrorSpy.mockRestore();
  });

  it("calls API only once on mount", async () => {
    axios.get.mockResolvedValue({ data: "Hello" });

    const { rerender } = render(<ApiTest />);

    await waitFor(() => {
      expect(axios.get).toHaveBeenCalledTimes(1);
    });

    rerender(<ApiTest />);

    // Should still be called only once (useEffect dependency array is empty)
    expect(axios.get).toHaveBeenCalledTimes(1);
  });

  it("renders h1 element", () => {
    axios.get.mockResolvedValue({ data: "Test" });
    render(<ApiTest />);

    const heading = screen.getByRole("heading", { level: 1 });
    expect(heading).toBeInTheDocument();
  });

  it("displays empty heading before data loads", () => {
    axios.get.mockImplementation(() => new Promise(() => {}));
    render(<ApiTest />);

    const heading = screen.getByRole("heading");
    expect(heading.textContent).toBe("");
  });

  it("handles different response types", async () => {
    axios.get.mockResolvedValue({ data: 12345 });

    render(<ApiTest />);

    await waitFor(() => {
      const heading = screen.getByRole("heading");
      expect(heading.textContent).toBe("12345");
    });
  });

  it("uses correct API endpoint", async () => {
    axios.get.mockResolvedValue({ data: "Response" });

    render(<ApiTest />);

    await waitFor(() => {
      expect(axios.get).toHaveBeenCalledWith("http://localhost:8080/api/hello");
    });
  });
});
