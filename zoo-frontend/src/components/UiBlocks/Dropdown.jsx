import React, { useState, useRef, useEffect } from "react";
import styles from "./Dropdown.module.css";
import { ChevronDown } from "lucide-react";

const Dropdown = ({ options, onSelect }) => {
  const [isOpen, setIsOpen] = useState(false);
  const [selectedValue, setSelectedValue] = useState(null);
  const dropdownRef = useRef(null);

  useEffect(() => {
    const handleClickOutside = (event) => {
      if (dropdownRef.current && !dropdownRef.current.contains(event.target)) {
        setIsOpen(false);
      }
    };

    document.addEventListener("mousedown", handleClickOutside);
    return () => document.removeEventListener("mousedown", handleClickOutside);
  }, []);

  const handleToggle = () => {
    setIsOpen(!isOpen);
  };

  const handleSelect = (option) => {
    setSelectedValue(option);
    if (onSelect) onSelect(option);
    setIsOpen(false);
  };

  return (
    <div className={styles.dropdownContainer} ref={dropdownRef}>
      <button onClick={handleToggle} className={styles.dropdownToggle}>
        <span className={styles.selectedContent}>
          {selectedValue ? (
            <>
              <span className={styles.icon}>{selectedValue.symbol}</span>
              <span>{selectedValue.label}</span>
            </>
          ) : (
            "Velg sortering..."
          )}
        </span>
        <ChevronDown
          className={`${styles.chevron} ${isOpen ? styles.chevronOpen : ""}`}
          size={20}
        />
      </button>

      {isOpen && (
        <div className={styles.dropdownMenu}>
          {options.map((option) => (
            <button
              key={option.value}
              onClick={() => handleSelect(option)}
              className={`${styles.dropdownItem} ${
                selectedValue?.value === option.value ? styles.selected : ""
              }`}
            >
              <span className={styles.icon}>{option.symbol}</span>
              <span>{option.label}</span>
            </button>
          ))}
        </div>
      )}
    </div>
  );
};

export default Dropdown;
