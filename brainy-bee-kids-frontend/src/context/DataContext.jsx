import { createContext, useState } from "react";

export const DataContext = createContext();

export const DataContextProvider = ({ children }) => {
  const [isLoading, setIsLoading] = useState(false);
  // Get Parent JWT Token
const getAuthHeaders = () => {
  const token = localStorage.getItem("parentToken");

  return {
    Authorization: `Bearer ${token}`,
  };
};

  // Parent Registration
  const registerParent = async (parentData) => {
    setIsLoading(true);

    try {
      const response = await fetch(
        "http://localhost:8081/api/parents/register",
        {
          method: "POST",
          headers: {
            "Content-Type": "application/json",
          },
          body: JSON.stringify(parentData),
        }
      );

      const data = await response.json().catch(() => ({}));

      if (!response.ok) {
        throw new Error(
          data.message || `Registration failed: ${response.status}`
        );
      }

      return data;
    } catch (error) {
      console.error("Registration error:", error);
      throw error;
    } finally {
      setIsLoading(false);
    }
  };

  // Parent Login
  const loginParent = async (loginData) => {
    setIsLoading(true);

    try {
      const response = await fetch(
        "http://localhost:8081/api/parents/login",
        {
          method: "POST",
          headers: {
            "Content-Type": "application/json",
          },
          body: JSON.stringify(loginData),
        }
      );

      const data = await response.json().catch(() => ({}));

      if (!response.ok) {
        throw new Error(
          data.message || `Login failed: ${response.status}`
        );
      }

      return data;
    } catch (error) {
      console.error("Login error:", error);
      throw error;
    } finally {
      setIsLoading(false);
    }
  };

  // Get Kids by Parent ID
  const getKidsByParentId = async (parentId) => {
    setIsLoading(true);

    try {
      const response = await fetch(
  `http://localhost:8081/api/kids/parent/${parentId}`,
  {
    headers: getAuthHeaders(),
  }
);
      const data = await response.json().catch(() => ({}));

      if (!response.ok) {
        throw new Error(
          data.message || `Unable to retrieve kids: ${response.status}`
        );
      }
    return data;
    } catch (error) {
      console.error("Get kids error:", error);
      throw error;
    } finally {
      setIsLoading(false);
    }
  };

  // Get Total Screen Time by Kid ID
  const getTotalScreenTimeByKidId = async (kidId) => {
    setIsLoading(true);

    try {
      const response = await fetch(
  `http://localhost:8081/api/screen-time/kid/${kidId}/total`,
  {
    headers: getAuthHeaders(),
  }
);

      const data = await response.json();

      if (!response.ok) {
        throw new Error(
          `Unable to retrieve screen time: ${response.status}`
        );
      }

      return data;
    } catch (error) {
      console.error("Get screen time error:", error);
      throw error;
    } finally {
      setIsLoading(false);
    }
  };

  // Save Screen Time
  const saveScreenTime = async (screenTimeData) => {
    setIsLoading(true);

    try {
      const response = await fetch(
  "http://localhost:8081/api/screen-time",
  {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      ...getAuthHeaders(),
    },
    body: JSON.stringify(screenTimeData),
  }
);

      const data = await response.json().catch(() => ({}));

      if (!response.ok) {
        throw new Error(
          data.message || `Unable to save screen time: ${response.status}`
        );
      }

      return data;
    } catch (error) {
      console.error("Save screen time error:", error);
      throw error;
    } finally {
      setIsLoading(false);
    }
  };


  // Get Game Results by Kid ID
  const getGameResultsByKidId = async (kidId) => {
    setIsLoading(true);

    try {
      const response = await fetch(
  `http://localhost:8081/api/game-results/kid/${kidId}`,
  {
    headers: getAuthHeaders(),
  }
);

      const data = await response.json();

      if (!response.ok) {
        throw new Error(
          `Unable to retrieve game results: ${response.status}`
        );
      }

      return data;
    } catch (error) {
      console.error("Get game results error:", error);
      throw error;
    } finally {
      setIsLoading(false);
    }
  };

  // Get Kid by Name
const getKidsByName = async (fullName) => {
  setIsLoading(true);

  try {
    const response = await fetch(
      `http://localhost:8081/api/kids/search?fullName=${encodeURIComponent(fullName)}`
    );

    const data = await response.json();

    if (!response.ok) {
      throw new Error(
        `Unable to find kid: ${response.status}`
      );
    }

    return data;
  } catch (error) {
    console.error("Get kid by name error:", error);
    throw error;
  } finally {
    setIsLoading(false);
  }
};
// Kid Login
const loginKid = async (fullName) => {
  setIsLoading(true);

  try {
    const response = await fetch(
      "http://localhost:8081/api/kids/login",
      {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({ fullName }),
      }
    );

    const data = await response.json().catch(() => ({}));

    if (!response.ok) {
      throw new Error(
        data.message || `Kid login failed: ${response.status}`
      );
    }

    return data;
  } catch (error) {
    console.error("Kid login error:", error);
    throw error;
  } finally {
    setIsLoading(false);
  }
};
  // Save Game Result
  const saveGameResult = async (gameResult) => {
    setIsLoading(true);

    try {
      const response = await fetch(
  "http://localhost:8081/api/game-results",
  {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      ...getAuthHeaders(),
    },
    body: JSON.stringify(gameResult),
  }
);

      const data = await response.json().catch(() => ({}));

      if (!response.ok) {
        throw new Error(
          data.message || `Unable to save game result: ${response.status}`
        );
      }

      return data;
    } catch (error) {
      console.error("Save game result error:", error);
      throw error;
    } finally {
      setIsLoading(false);
    }
  };


  return (
    <DataContext.Provider
      value={{
  isLoading,
  registerParent,
  loginParent,
  getKidsByParentId,
  getTotalScreenTimeByKidId,
  getGameResultsByKidId,
  getKidsByName,
  saveGameResult,
  saveScreenTime,
  loginKid,
}}
    >
      {children}
    </DataContext.Provider>
  );
};

