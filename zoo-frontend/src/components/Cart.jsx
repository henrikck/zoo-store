import React from "react";
import styles from "./Cart.module.css";
import { Plus, Minus, X } from "lucide-react";

const Cart = ({ cartItems = [], onUpdateQuantity, onRemoveItem }) => {
  if (!Array.isArray(cartItems) || cartItems.length === 0) {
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

  return (
    <div className={styles.container}>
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
    </div>
  );
};

export default Cart;
