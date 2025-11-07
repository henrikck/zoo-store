import React, { useEffect, useState } from "react";
import styles from "../styles/Cart.module.css";
import { Plus, Minus, X } from "lucide-react";
import { AddCart } from "./API/APIfunctions.jsx";

const Cart = ({
  cartItems = [],
  onUpdateQuantity,
  onRemoveItem,
  username = "",
}) => {
  const backend = "http://localhost:8080";
  const [showReciept, setShowReciept] = useState(false);
  const [receiptItems, setReceiptItems] = useState([]);

  // debounce
  useEffect(() => {
    if (!username) return;
    const timeoutId = setTimeout(async () => {
      const cart = {
        cartItems: cartItems.map((item) => ({
          species: item.species,
          price: item.price,
          diet: item.diet || "OMNIVORE",
          imagePath: item.imagePath,
          quantity: item.quantity,
        })),
      };

      const path = `${backend}/api/cart/addcart?username=${username}`;
      try {
        await AddCart(path, cart);
      } catch (e) {
        console.error("Failed to save cart:", e);
      }
    }, 500);

    return () => clearTimeout(timeoutId);
  }, [cartItems, username]);

  if (!showReciept && (!Array.isArray(cartItems) || cartItems.length === 0)) {
    return <div className={styles.container}>Cart is empty</div>;
  }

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

  const calculateReceiptTotal = () => {
    return receiptItems.reduce((total, item) => {
      return total + parsePrice(item.price) * item.quantity;
    }, 0);
  };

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
      const path = `${backend}/api/cart/addcart?username=${username}`;
      try {
        await AddCart(path, cart);
      } catch (e) {
        console.error("Clear cart failed:", e);
      }
    }
    receiptItems.forEach((item) => onRemoveItem(item.id));
    setShowReciept(false);
  };

  const handleCheckout = () => {
    setReceiptItems([...cartItems]);
    setShowReciept(true);
  };

  return (
    <div className={styles.container}>
      {showReciept ? (
        <div className={styles.receiptContainer}>
          <h3 className={styles.receiptTitle}>Thank you for your purchase!</h3>
          <h4 className={styles.receiptSubtitle}>Your order:</h4>
          <ul className={styles.receiptList}>
            {receiptItems.map((item) => (
              <li key={item.id} className={styles.receiptItem}>
                {item.species}: {item.quantity} x {item.price} ={" "}
                {item.quantity * parsePrice(item.price)},-
              </li>
            ))}
          </ul>
          <div className={styles.receiptTotal}>
            Total: {calculateReceiptTotal()},-
          </div>
          <div className={styles.receiptButtons}>
            <button onClick={handleDownload} className={styles.checkout}>
              Download reciept
            </button>
            <button onClick={handleCloseReceipt} className={styles.checkout}>
              Close
            </button>
          </div>
        </div>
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
                <span className={styles.itemPrice}>
                  {item.quantity > 1 ? (
                    <span>
                      {item.quantity} x {item.price} ={" "}
                      {parsePrice(item.price) * item.quantity}
                    </span>
                  ) : (
                    <span>{item.price}</span>
                  )}
                  ,-
                </span>
              </div>
              <div className={styles.quantityControls}>
                <button
                  className={styles.minus}
                  onClick={() => onUpdateQuantity(item.id, item.quantity - 1)}
                  disabled={item.quantity <= 1}
                >
                  <Minus size={16} />
                </button>
                <span className={styles.quantity}>{item.quantity}</span>
                <button
                  className={styles.plus}
                  onClick={() => onUpdateQuantity(item.id, item.quantity + 1)}
                >
                  <Plus size={16} />
                </button>
              </div>
            </div>
          ))}
          <div className={styles.total}>
            <strong>Total:</strong> {calculateTotal()},-
            <button onClick={handleCheckout} className={styles.checkout}>
              Checkout
            </button>
          </div>
        </div>
      )}
    </div>
  );
};

export default Cart;
