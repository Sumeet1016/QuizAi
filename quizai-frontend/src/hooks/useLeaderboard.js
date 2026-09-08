// src/hooks/useLeaderboard.js
import { useState, useEffect } from "react";
import { analyticsApi } from "../api/index.js";

export const useLeaderboard = (quizId = null) => {
    const [data, setData] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    const fetchLeaderboard = async (id) => {
        try {
            setLoading(true);
            setError(null);
            
            let response;
            if (id) {
                response = await analyticsApi.quizLeader(id);
            } else {
                response = await analyticsApi.leaderboard();
            }
            
            setData(response.data.data);
        } catch (err) {
            setError(err.message || "Failed to fetch leaderboard");
            console.error("Error fetching leaderboard:", err);
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchLeaderboard(quizId);
    }, [quizId]);

    return { data, loading, error, refetch: fetchLeaderboard };
};