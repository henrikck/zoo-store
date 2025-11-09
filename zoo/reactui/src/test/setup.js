import { expect, afterEach, beforeEach } from "vitest";
import { cleanup } from "@testing-library/react";
import "@testing-library/dom";

// Mock localStorage
const localStorageMock = (() => {
  let store = {};

  return {
    getItem: (key) => store[key] || null,
    setItem: (key, value) => {
      store[key] = value.toString();
    },
    removeItem: (key) => {
      delete store[key];
    },
    clear: () => {
      store = {};
    },
  };
})();

if (typeof global !== "undefined") {
  global.localStorage = localStorageMock;
}

beforeEach(() => {
  localStorage.clear();
});

afterEach(() => {
  cleanup();
});

// Extend expect matchers
expect.extend({
  toBeInTheDocument(received) {
    const pass = received !== null && received !== undefined;
    return {
      pass,
      message: () =>
        pass
          ? `expected element not to be in the document`
          : `expected element to be in the document`,
    };
  },
  toHaveAttribute(received, attr, value) {
    const hasAttr =
      received && received.hasAttribute && received.hasAttribute(attr);
    const attrValue =
      received && received.getAttribute ? received.getAttribute(attr) : null;

    // Handle expect.stringContaining
    if (value && typeof value === "object" && value.asymmetricMatch) {
      const pass = hasAttr && value.asymmetricMatch(attrValue);
      return {
        pass,
        message: () =>
          pass
            ? `expected element not to have attribute "${attr}" matching pattern`
            : `expected element to have attribute "${attr}" matching pattern`,
      };
    }

    const pass = value !== undefined ? hasAttr && attrValue === value : hasAttr;

    return {
      pass,
      message: () =>
        pass
          ? `expected element not to have attribute "${attr}"${value !== undefined ? ` with value "${value}"` : ""}`
          : `expected element to have attribute "${attr}"${value !== undefined ? ` with value "${value}"` : ""}`,
    };
  },
  toHaveTextContent(received, text) {
    const textContent = received?.textContent || "";
    const pass = textContent === text || textContent.includes(text);
    return {
      pass,
      message: () =>
        pass
          ? `expected element not to have text content "${text}"`
          : `expected element to have text content "${text}"`,
    };
  },
  toBeDisabled(received) {
    const pass =
      received &&
      (received.disabled === true || received.hasAttribute("disabled"));
    return {
      pass,
      message: () =>
        pass
          ? `expected element not to be disabled`
          : `expected element to be disabled`,
    };
  },
});
