import React from "react";
import "./ErrorMessage.css";

function ErrorMessage({ message, type = "error" }) {
  if (!message) {
    return null;
  }

  return (
    <p className={`input-message ${type}`} role="alert">
      {message}
    </p>
  );
}

export default ErrorMessage;
