
import { createContext, useState } from "react";

export const DataContext = createContext();

export const DataContextProvider = ({ children }) => {
  const [isLoading, setIsLoading] = useState(false);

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

      const data = await response.json();

      if (!response.ok) {
        throw new Error(
          data.message || `ERROR - Status ${response.status}`
        );
      }

      return data;
    } catch (error) {
      console.error(error.message);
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
      }}
    >
      {children}
    </DataContext.Provider>
  );
};
