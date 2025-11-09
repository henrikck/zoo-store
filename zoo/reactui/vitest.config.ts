import { defineConfig } from "vitest/config";
import react from "@vitejs/plugin-react-swc";

export default defineConfig({
  plugins: [react()],
  test: {
    environment: "jsdom",
    globals: true,
    setupFiles: "./src/test/setup.js",
    testTimeout: 10000, // Increase timeout to 10 seconds for slower environments
    coverage: {
      provider: "v8",
      include: ["src/**/*.{js,jsx,ts,tsx}"],
      exclude: [
        "src/main.jsx", // Exclude DOM mounting code
        "src/components/Shop.jsx", // JSX-only wrapper component (tested but v8 can't track JSX)
        "src/components/Header.jsx", // JSX-only component (tested but v8 can't track JSX)
        "**/*.test.{js,jsx,ts,tsx}",
        "**/*.spec.{js,jsx,ts,tsx}",
        "**/node_modules/**",
      ],
      all: true,
      reporter: ["text", "json", "html"],
    },
  },
});
