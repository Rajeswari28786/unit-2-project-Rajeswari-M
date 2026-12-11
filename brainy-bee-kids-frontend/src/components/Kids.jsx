import React, { useState, useContext } from "react";
import { useNavigate } from "react-router-dom";
import { DataContext } from "../context/DataContext.jsx";
import "./Kids.css";

function Kids() {
  const [kidsName, setKidsName] = useState("");
  const [error, setError] = useState("");

  const navigate = useNavigate();
  const { getKidsByName, isLoading } = useContext(DataContext);

  const handleSubmit = async (event) => {
    event.preventDefault();

    const enteredName = kidsName.trim();

    if (!enteredName) {
      setError("Please enter your name.");
      return;
    }

    try {
      setError("");

      const matchingKids = await getKidsByName(enteredName);

      if (matchingKids.length === 1) {
        const registeredKid = matchingKids[0];

        localStorage.setItem(
          "currentKid",
          JSON.stringify(registeredKid)
        );

        navigate("/kids-zone");
      } else if (matchingKids.length > 1) {
        setError(
          "More than one child has this name. Please ask your parent for help."
        );
      } else {
        setError(
          "Sorry, this name is not registered. Please ask your parent to create an account."
        );
      }
    } catch (err) {
      console.error("Kids login error:", err);
      setError(
        "Unable to connect to the server. Please try again."
      );
    }
  };

  return (
    <div className="kids-page">
      <div className="kids-login">
        <h1>🐝 Welcome to Kids Zone! 🐝</h1>

        <p>Enter your name to get started.</p>

        <form onSubmit={handleSubmit}>
          <input
            type="text"
            placeholder="Enter your name"
            value={kidsName}
            onChange={(event) => {
              setKidsName(event.target.value);
              setError("");
            }}
          />

          <button type="submit" disabled={isLoading}>
            {isLoading ? "Please wait..." : "Enter Kids Zone"}
          </button>
        </form>

        {error && (
          <p className="error-message">{error}</p>
        )}
      </div>
    </div>
  );
}

export default Kids;
