import React, { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { DataContext } from "../context/DataContext.jsx";
import "./KidsZone.css";

// Reusable Game Card
function GameCard({ title, description, image, path }) {
  const navigate = useNavigate();

  return (
    <div className="game-card">
      <img src={image} alt={title} width={200} height={200} />
      <h2>{title}</h2>
      <p>{description}</p>
      <button onClick={() => navigate(path)}>
        Play {title}
      </button>
    </div>
  );
}

// Reusable Screen Time Component
function ScreenTime({ screenTime }) {
  const minutes = Math.floor(screenTime / 60);
  const seconds = screenTime % 60;

  return (
    <div className="screen-time">
      <h2>Your Screen Time</h2>
      <p>{minutes} minutes {seconds} seconds</p>
    </div>
  );
}

// Parent Component
function KidsZone() {
  
const [elapsedSeconds, setElapsedSeconds] = useState(0);
const navigate = useNavigate();
const savedKid = localStorage.getItem("currentKid");
const currentKid = savedKid ? JSON.parse(savedKid) : null;


  // Display the current session time while on Kids Zone
  useEffect(() => {
  if (!currentKid?.kidId) return;

  const updateElapsedTime = () => {
    const sessionStart = Number(
      localStorage.getItem("brainyBeeScreenTimeStart")
    );

    if (sessionStart) {
      const elapsed = Math.floor(
        (Date.now() - sessionStart) / 1000
      );
      setElapsedSeconds(Math.max(0, elapsed));
    } else {
      setElapsedSeconds(0);
    }
  };

  updateElapsedTime();

  const timer = setInterval(updateElapsedTime, 1000);

  return () => clearInterval(timer);
}, [currentKid?.kidId]);
  // Logout
  const handleLogout = () => {
  // Tell ScreenTimeTracker to save the final session
  // before clearing the child's login information.
  localStorage.setItem("brainyBeeKidLogoutPending", "true");

  navigate("/kids");
};

  const games = [
    {
      title: "Quiz",
      description: "Test your knowledge!",
      image: `${import.meta.env.BASE_URL}images/quiz.png`,
      path: "/quiz",
    },
    {
      title: "Puzzle",
      description: "Challenge your brain!",
      image: `${import.meta.env.BASE_URL}images/puzzle.png`,
      path: "/puzzle",
    },
    {
      title: "Memory Game",
      description: "Test your memory!",
      image: `${import.meta.env.BASE_URL}images/memory.png`,
      path: "/memory",
    },
  ];

  return (
    <div className="kids-zone">
      <h1>
        Welcome, {currentKid?.fullName || "Friend"}!
      </h1>

      <p>Get ready to learn, play and grow!</p>

   <ScreenTime screenTime={elapsedSeconds} />

      <div className="games">
        {games.map((game) => (
          <GameCard
            key={game.title}
            title={game.title}
            description={game.description}
            image={game.image}
            path={game.path}
          />
        ))}
      </div><br></br>
      <div className="logout-section">
  <button onClick={handleLogout}>Logout</button>
</div>
    </div>
  );
}

export default KidsZone;
