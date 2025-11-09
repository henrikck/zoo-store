# Testing Documentation

## Running Tests

```bash
# Run all tests
npm run test
mvn clean test

# Run with coverage report
npm run coverage
```

## Coverage Configuration

### Excluded Files

The following files are excluded from coverage reports:

1. **`src/main.jsx`** - DOM mounting code (not testable, no business logic)
2. **`src/components/Header.jsx`** - Pure JSX component (tested but v8 can't instrument)
3. **`src/components/Shop.jsx`** - Pure JSX wrapper (tested but v8 can't instrument)

### Why Are Header and Shop Excluded?

These components contain **only JSX return statements** with no JavaScript logic:

```jsx
// Shop.jsx - Pure JSX wrapper
function Shop() {
  return (
    <>
      <Header />
      <div className="card">
        <AnimalGrid />
      </div>
    </>
  );
}
```

```jsx
// Header.jsx - Pure JSX display
function Header() {
  return (
    <header>
      <img src={logo} alt="zoo logo" />
      <h1>ZOO SHOPPING CENTRE</h1>
      <p>Logged in as: {localStorage.getItem("user")}</p>
    </header>
  );
}
```

**The v8 coverage tool cannot instrument pure JSX** because there are no JavaScript statements to track. However:

- Both components ARE fully tested
- Coverage JSON confirms functions are called
- All rendered content is verified in tests

## Notes

- Act warnings in console are informational and don't affect test results
- All async operations properly use `waitFor` from Testing Library
- Tests use mocked axios for API calls
- localStorage is automatically cleared between tests

## About the use of AI to write tests

- Many of the tests were written with the help of Claude code.
- Before writing any tests, research was conducted to ensure best practices were followed and that the best libraries were used.
- After writing tests, they were reviewed and refined to ensure clarity and maintainability.

## How to Extend These Tests
### Adding a New Backend Test
```java
@SpringBootTest
@AutoConfigureMockMvc
class MyNewIntegrationTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper mapper;

    @Test
    void myTest(@TempDir Path tempDir) throws Exception {
        // Use TestFixtures for common data
        Map<String, Object> cart = TestFixtures.createSingleItemCartRequest(
            "Lion", 1000, 1, "lion.png", "CARNIVORE"
        );

        // Perform API call
        mockMvc.perform(put("/api/cart/addcart")
            .param("username", "testuser")
            .content(toJson(cart)))
            .andExpect(status().isOk());
    }
}
```

### Adding a New Frontend Test
```javascript
describe("My New Integration Test", () => {
  beforeEach(() => {
    vi.clearAllMocks();
    localStorage.clear();
    axios.get.mockResolvedValue({ data: mockData });
  });

  it("should test my workflow", async () => {
    const user = userEvent.setup();
    render(<MyComponent />);

    await waitFor(() => {
      expect(screen.getByText("expected")).toBeInTheDocument();
    });
  });
});
```
