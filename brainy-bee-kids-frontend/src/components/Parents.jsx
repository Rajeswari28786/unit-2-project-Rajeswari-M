import React, { useState, useContext } from "react";
import { DataContext } from "../context/DataContext.jsx";
import "./Parents.css";
import Button from "./Button";


function Parents() {
 const {
  loginParent,
  getKidsByParentId,
  getTotalScreenTimeByKidId,
  getGameResultsByKidId,
  updateGameResult,
  deleteGameResult,
  isLoading,
} = useContext(DataContext);
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [parent, setParent] = useState(null);
  const [kids, setKids] = useState([]);
  const [screenTimes, setScreenTimes] = useState({});
  const [gameResults, setGameResults] = useState({});
  const [error, setError] = useState("");
  const [editingResultId, setEditingResultId] = useState(null);
  const [editedScore, setEditedScore] = useState("");
  const [actionMessage, setActionMessage] = useState("");

  const handleLogin = async(event) => {
    event.preventDefault();
    setError("");
    try {
      // Step 1: Login parent
      const parentData = await loginParent({
        email: email.trim(),
        password: password,
      });
      localStorage.setItem("parentToken", parentData.token);

      // Step 2: Get kids using parent ID
      const kidsData = await getKidsByParentId(
        parentData.parentId
      );
       
      const screenTimeData = {};
      for (const kid of kidsData) {
      const totalSeconds = await getTotalScreenTimeByKidId(kid.kidId);
      screenTimeData[kid.kidId] = totalSeconds;
      }
      // Get game results for each kid
      const gameResultData = {};
      for (const kid of kidsData) {
      const results = await getGameResultsByKidId(kid.kidId);
      gameResultData[kid.kidId] = results;
      }

      // Step 3: Save parent and kids information
      setParent(parentData);
      setKids(kidsData);
      setPassword("");
      setScreenTimes(screenTimeData);
      setGameResults(gameResultData);
    } catch (error) {
      setError(error.message || "Login failed. Please try again.");
    }
  };

    const handleLogout = () => {
    setParent(null);
    setKids([]);
    setScreenTimes({});
    setGameResults({});
    setEmail("");
    setPassword("");
    setError("");
    localStorage.removeItem("parentToken");
  };
// Start editing a quiz result
const handleEdit = (result) => {
  setEditingResultId(result.resultId);
  setEditedScore(String(result.score));
  setActionMessage("");
};

// Cancel editing
const handleCancelEdit = () => {
  setEditingResultId(null);
  setEditedScore("");
};

// Refresh game results for one child
const refreshGameResults = async (kidId) => {
  const results = await getGameResultsByKidId(kidId);

  setGameResults((previousResults) => ({
    ...previousResults,
    [kidId]: results,
  }));
};

// Update game result
const handleUpdate = async (result) => {
  const newScore = Number(editedScore);

  if (
    editedScore.trim() === "" ||
    !Number.isInteger(newScore) ||
    newScore < 0 ||
    newScore > result.totalQuestions
  ) {
    setActionMessage(
      `Please enter a valid score between 0 and ${result.totalQuestions}.`
    );
    return;
  }

  try {
    await updateGameResult(result.resultId, {
      kidId: result.kidId,
      gameType: result.gameType,
      score: newScore,
      totalQuestions: result.totalQuestions,
    });

    await refreshGameResults(result.kidId);

    setEditingResultId(null);
    setEditedScore("");
    setActionMessage("Game result updated successfully!");
  } catch (error) {
    setActionMessage(error.message || "Unable to update game result.");
  }
};

// Delete game result
const handleDelete = async (result) => {
  const confirmed = window.confirm(
    "Are you sure you want to delete this game result?"
  );

  if (!confirmed) return;

  try {
    await deleteGameResult(result.resultId);

    await refreshGameResults(result.kidId);

    setActionMessage("Game result deleted successfully!");
  } catch (error) {
    setActionMessage(error.message || "Unable to delete game result.");
  }
};
   
  
if (parent) {
  return (
    <div className="parent-dashboard">
      <h1>Welcome, {parent.fullName}!</h1>

      <h2>Parent Dashboard</h2>
      {actionMessage && (
  <p role="status">{actionMessage}</p>
)}

      <div className="child-info">
        <h2>Kids Information</h2>

        {kids.length > 0 ? (
          kids.map((kid) => {
            const totalSeconds = screenTimes[kid.kidId] || 0;
            const minutes = Math.floor(totalSeconds / 60);
            const seconds = totalSeconds % 60;

            return (
              <div key={kid.kidId}>
                <p>
                  <strong>Kids Name:</strong> {kid.fullName}
                </p>

                <p>
                  <strong>Screen Time:</strong>{" "}
                  {minutes} minutes {seconds} seconds
                </p>

                
  <div>
  <strong>Game Results:</strong>

  {gameResults[kid.kidId]?.length > 0 ? (
    gameResults[kid.kidId].map((result) => (
      <div key={result.resultId} className="game-result">
        <p>
          {result.gameType}:{" "}
          {result.gameType === "QUIZ"
            ? `${result.score} / ${result.totalQuestions}`
            : "Completed"}
          <br />
          Completed: {new Date(result.completedAt).toLocaleString()}
        </p>

        {editingResultId === result.resultId ? (
          <div>
            <label htmlFor={`score-${result.resultId}`}>
              Update Score:
            </label>

            <input
              id={`score-${result.resultId}`}
              type="number"
              min="0"
              max={result.totalQuestions}
              value={editedScore}
              onChange={(event) => setEditedScore(event.target.value)}
            />

            <button
              type="button"
              onClick={() => handleUpdate(result)}
            >
              Save
            </button>

            <button
              type="button"
              onClick={handleCancelEdit}
            >
              Cancel
            </button>
          </div>
        ) : (
          <div className="game-result-actions">
  <Button text="Edit" onClick={() => handleEdit(result)} />
  <Button text="Delete" onClick={() => handleDelete(result)} />
</div>
        )}
      </div>
    ))
  ) : (
    <p>No games completed yet.</p>
  )}
</div>
              </div>
            );
          })
        ) : (
          <p>No children found for this parent.</p>
        )}
      </div>

      <Button text="Logout" onClick={handleLogout} />
    </div>
  );
}


  return (
    <div className="parents-page">
    <div className="parent-login">

      <h1>Parents Dashboard</h1>

      <p>
        Enter your registered name to check your child's progress.
      </p>

      <form onSubmit={handleLogin}>
          <label htmlFor="parentEmail">Email</label>

          <input
            id="parentEmail"
            type="email"
            placeholder="Enter your registered email"
            value={email}
            onChange={(event) => {
              setEmail(event.target.value);
              setError("");
            }}
            required
          />

          <label htmlFor="parentPassword">Password</label>

          <input
            id="parentPassword"
            type="password"
            placeholder="Enter your password"
            value={password}
            onChange={(event) => {
              setPassword(event.target.value);
              setError("");
            }}
            required
          />

          <Button
            text={isLoading ? "Logging in..." : "Login"}
            type="submit"
          />
        </form>

        {error && (
          <p className="error-message" role="alert">
            {error}
          </p>
        )}
      </div>
    </div>
  );
}

export default Parents;