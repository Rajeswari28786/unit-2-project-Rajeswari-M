
import React, { useEffect, useState, useContext } from "react";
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
  const [savedScreenTime, setSavedScreenTime] = useState(0);
const [elapsedSeconds, setElapsedSeconds] = useState(0);
  const navigate = useNavigate();

  const { getTotalScreenTimeByKidId } = useContext(DataContext);

  const savedKid = localStorage.getItem("currentKid");
  const currentKid = savedKid ? JSON.parse(savedKid) : null;

  // Load screen time already saved in the backend
  useEffect(() => {
    if (!currentKid?.kidId) return;

    let active = true;

    const loadScreenTime = async () => {
      try {
        const total = await getTotalScreenTimeByKidId(currentKid.kidId);

const sessionStart = Number(
  localStorage.getItem("brainyBeeScreenTimeStart")
);

const elapsedSeconds = sessionStart
  ? Math.floor((Date.now() - sessionStart) / 1000)
  : 0;

if (active) setSavedScreenTime(Number(total) || 0);
      } catch (error) {
        console.error("Unable to load screen time:", error);
      }
    };

    loadScreenTime();

    return () => {
      active = false;
    };
  }, [currentKid?.kidId]);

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
    localStorage.removeItem("currentKid");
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

    <ScreenTime screenTime={savedScreenTime + elapsedSeconds} />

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
