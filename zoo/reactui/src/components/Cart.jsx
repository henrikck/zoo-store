import React, { useEffect, useState } from "react";
import { Plus, Minus, X } from "lucide-react";
import { addCart } from "./API/APIfunctions.jsx";
import "../styles/Cart.css";

const Cart = ({
  cartItems = [],
  onUpdateQuantity,
  onRemoveItem,
  username = "",
}) => {
  const [showReceipt, setShowReceipt] = useState(false);
  const [receiptItems, setReceiptItems] = useState([]);

  // Debounce (500ms) after inactivity
  useEffect(() => {
    if (!username) return;
    const timeoutId = setTimeout(async () => {
      handleSave();
    }, 500);
    return () => clearTimeout(timeoutId);
  }, [cartItems, username]);

  const handleSave = async () => {
    const cart = {
      cartItems: cartItems.map((item) => ({
        species: item.species,
        price: item.price,
        diet: item.diet || "OMNIVORE",
        imagePath: item.imagePath,
        quantity: item.quantity,
      })),
    };
    try {
      await addCart(username, cart);
    } catch (e) {
      console.error("Failed to save cart:", e);
    }
  };

  if (!showReceipt && (!Array.isArray(cartItems) || cartItems.length === 0)) {
    return <div className="cart-container">Cart is empty</div>;
  }

  const parsePrice = (p) => {
    if (p == null) return 0;
    const digits = String(p).replace(/\D/g, "");
    return digits ? parseInt(digits, 10) : 0;
  };

  const calculateTotal = () =>
    cartItems.reduce(
      (total, item) => total + parsePrice(item.price) * item.quantity,
      0,
    );

  const calculateReceiptTotal = () =>
    receiptItems.reduce(
      (total, item) => total + parsePrice(item.price) * item.quantity,
      0,
    );

  const handleDownload = () => {
    const receiptText = `
RECEIPT
==========================================
Thank you for your purchase!

Your order:
${receiptItems
  .map(
    (item) =>
      `${item.species}: ${item.quantity} x ${item.price} = ${item.quantity * parsePrice(item.price)},-`,
  )
  .join("\n")}

==========================================
Total: ${calculateReceiptTotal()},-
==========================================
    `.trim();

    const blob = new Blob([receiptText], { type: "text/plain" });
    const url = URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href = url;
    link.download = `receipt-${new Date().toISOString().slice(0, 10)}.txt`;
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    URL.revokeObjectURL(url);
  };

  const handleCloseReceipt = async () => {
    const cart = {
      cartItems: receiptItems.map((item) => ({
        species: item.species,
        price: item.price,
        diet: item.diet || "OMNIVORE",
        imagePath: item.imagePath,
        quantity: 0,
      })),
    };
    if (username) {
      try {
        await addCart(username, cart);
      } catch (e) {
        console.error("Clear cart failed:", e);
      }
    }
    receiptItems.forEach((item) => onRemoveItem(item.id));
    setShowReceipt(false);
  };

  const handleCheckout = () => {
    setReceiptItems([...cartItems]);
    setShowReceipt(true);
  };

  return (
    <div className="cart-container">
      {showReceipt ? (
        <div className="cart-receipt-container">
          <h3 className="cart-receipt-title">Thank you for your purchase!</h3>
          <h4 className="cart-receipt-subtitle">Your order:</h4>
          <ul className="cart-receipt-list">
            {receiptItems.map((item) => (
              <li key={item.id} className="cart-receipt-item">
                {item.species}: {item.quantity} x {item.price} ={" "}
                {item.quantity * parsePrice(item.price)},-
              </li>
            ))}
          </ul>
          <div className="cart-receipt-total">
            Total: {calculateReceiptTotal()},-
          </div>
          <div className="cart-receipt-buttons">
            <button onClick={handleDownload} className="cart-checkout">
              Download receipt
            </button>
            <button onClick={handleCloseReceipt} className="cart-checkout">
              Close
            </button>
          </div>
        </div>
      ) : (
        <div>
          <div>
            <h3 className="cart-title">Cart</h3>
            <button onClick={handleSave} className="cart-save-cart">
              Save Cart
            </button>
          </div>
          {cartItems.map((item) => (
            <div key={item.id} className="cart-item">
              <button
                className="cart-remove-button"
                onClick={() => onRemoveItem(item.id)}
                title="Remove item"
              >
                <X size={16} />
              </button>
              <div className="cart-item-info">
                <span className="cart-item-name">{item.species}</span>
                <span className="cart-item-price">
                  {item.quantity > 1 ? (
                    <span>
                      {item.quantity} x {item.price} ={" "}
                      {parsePrice(item.price) * item.quantity},-
                    </span>
                  ) : (
                    <span>{item.price}</span>
                  )}
                </span>
              </div>
              <div className="cart-quantity-controls">
                <button
                  className="cart-minus"
                  onClick={() => onUpdateQuantity(item.id, item.quantity - 1)}
                  disabled={item.quantity <= 1}
                >
                  <Minus size={16} />
                </button>
                <span className="cart-quantity">{item.quantity}</span>
                <button
                  className="cart-plus"
                  onClick={() => onUpdateQuantity(item.id, item.quantity + 1)}
                >
                  <Plus size={16} />
                </button>
              </div>
            </div>
          ))}
          <div className="cart-total">
            <strong>Total:</strong> {calculateTotal()},-
            <button onClick={handleCheckout} className="cart-checkout">
              Checkout
            </button>
          </div>
        </div>
      )}
    </div>
  );
};

export default Cart;
