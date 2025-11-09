import { api } from "./client";

// Get animals for grid
export async function getAnimals() {
  try {
    const res = await api.get("/animals");
    return res.data ?? [];
  } catch (e) {
    console.error("getAnimals failed:", e);
    return [];
  }
}

// Load Cart
export function getMyCart(username) {
  return api.get("/cart/mycart", { params: { username } });
}

// Update/replace old cart
export function addCart(username, cart) {
  return api.put("/cart/addcart", cart, { params: { username } });
}
