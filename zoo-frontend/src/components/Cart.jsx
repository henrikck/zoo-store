import React, { useState } from "react";
import styles from "./Cart.module.css";
import { Plus, Minus, X } from "lucide-react";
import axios from "axios";

const Cart = ({ cartItems = [], onUpdateQuantity, onRemoveItem }) => {
  const backend = "http://localhost:8080";
  const [showReciept, setShowReciept] = useState(false);
  const [reciept, setReciept] = useState([]);

  if (!Array.isArray(cartItems) || cartItems.length === 0) {
    return <div className={styles.container}>Cart is empty</div>;
  }

  const Reciept = () => {
    const handleDownload = () => {
      const receiptText = `
  RECEIPT
  ==========================================
  Thank you for your purchase!
  
  Your order:
  ${cartItems
    .map(
      (item) =>
        `${item.species}: ${item.quantity} x ${item.price} = ${item.quantity * parsePrice(item.price)},-`,
    )
    .join("\n")}
  
  ==========================================
  Total: ${calculateTotal()},-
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

    return (
      <div className={styles.receiptContainer}>
        <h3 className={styles.receiptTitle}>Thank you for your purchase!</h3>
        <h4 className={styles.receiptSubtitle}>Your order:</h4>
        <ul className={styles.receiptList}>
          {cartItems.map((item) => (
            <li key={item.id} className={styles.receiptItem}>
              {item.species}: {item.quantity} x {item.price} ={" "}
              {item.quantity * parsePrice(item.price)},-
            </li>
          ))}
        </ul>
        <div className={styles.receiptTotal}>Total: {calculateTotal()},-</div>
        <div>
          <button onClick={handleDownload} className={styles.checkout}>
            Download reciept
          </button>
        </div>
      </div>
    );
  };
  const parsePrice = (p) => {
    if (p == null) return 0;
    const digits = String(p).replace(/\D/g, "");
    return digits ? parseInt(digits, 10) : 0;
  };

  const calculateTotal = () => {
    return cartItems.reduce((total, item) => {
      return total + parsePrice(item.price) * item.quantity;
    }, 0);
  };
  const handleCheckout = async () => {
    const cart = {
      cartItems: cartItems.map((item) => ({
        species: item.species,
        price: item.price,
        diet: item.diet || "OMNIVORE",
        imagePath: item.imagePath,
        quantity: item.quantity,
      })),
    };
    setShowReciept(true);
    setReciept(Reciept);

    await axios.put(`${backend}/api/cart/save`, cart);
  };

  return (
    <div className={styles.container}>
      {showReciept ? (
        <div>{reciept}</div>
      ) : (
        <div>
          <h3 className={styles.title}>Cart</h3>
          {cartItems.map((item) => (
            <div key={item.id} className={styles.item}>
              <button
                className={styles.removeButton}
                onClick={() => onRemoveItem(item.id)}
                title="Remove item"
              >
                <X size={16} />
              </button>
              <div className={styles.itemInfo}>
                <span className={styles.itemName}>{item.species}</span>
                <span className={styles.itemPrice}>{item.price}</span>
              </div>
              <div className={styles.quantityControls}>
                <button
                  className={styles.quantityButton}
                  onClick={() => onUpdateQuantity(item.id, item.quantity - 1)}
                  disabled={item.quantity <= 1}
                >
                  <Minus size={16} />
                </button>
                <span className={styles.quantity}>{item.quantity}</span>
                <button
                  className={styles.quantityButton}
                  onClick={() => onUpdateQuantity(item.id, item.quantity + 1)}
                >
                  <Plus size={16} />
                </button>
              </div>
            </div>
          ))}
          <div className={styles.total}>
            <strong>Total:</strong> {calculateTotal()},-
          </div>
          <button onClick={handleCheckout} className={styles.checkout}>
            Checkout
          </button>
        </div>
      )}
    </div>
  );
};

export default Cart;
