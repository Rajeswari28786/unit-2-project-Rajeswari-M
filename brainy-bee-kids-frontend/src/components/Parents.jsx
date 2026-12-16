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
  isLoading,
} = useContext(DataContext);
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [parent, setParent] = useState(null);
  const [kids, setKids] = useState([]);
  const [screenTimes, setScreenTimes] = useState({});
  const [gameResults, setGameResults] = useState({});
  const [error, setError] = useState("");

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

   
  
if (parent) {
  return (
    <div className="parent-dashboard">
      <h1>Welcome, {parent.fullName}!</h1>

      <h2>Parent Dashboard</h2>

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
        <p key={result.resultId}>
          {result.gameType}: {result.score} / {result.totalQuestions}
          <br />
          Completed: {new Date(result.completedAt).toLocaleString()}
        </p>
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