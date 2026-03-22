import {
  Box,
  Button,
  Typography
} from "@mui/material";
import {
  BrowserRouter as Router,
  Routes,
  Route,
  Navigate
} from "react-router-dom";
import { useContext, useEffect } from "react";
import { AuthContext } from "react-oauth2-code-pkce";
import { useDispatch } from "react-redux";
import { setCredentials } from "./store/authSlice";

import ActivityDetail from "./components/ActivityDetail";
import ActivityForm from "./components/ActivityForm";
import ActivityList from "./components/ActivityList";

const ActivitiesPage = () => (
  <Box>
    <ActivityForm onActivitiesAdded= { () => window.location.reload()} />
    <ActivityList />
  </Box>
);

function App() {
  const { token, tokenData, logIn, logOut, isAuthenticated } =
    useContext(AuthContext);

  const dispatch = useDispatch();

  useEffect(() => {
    if (token && tokenData) {
      dispatch(setCredentials({ token, user: tokenData }));
    }
  }, [token, tokenData, dispatch]);

  return (
    <Router>
      {!token ? (
        // 🔹 Landing Page
        <Box
          display="flex"
          flexDirection="column"
          justifyContent="center"
          alignItems="center"
          minHeight="100vh"
          sx={{
            background: "linear-gradient(135deg, #e3f2fd, #ffffff)"
          }}
        >
          <Typography variant="h4" fontWeight={700} gutterBottom>
            Welcome to Fitness AI 🏋️
          </Typography>

          <Typography
            variant="body1"
            color="text.secondary"
            sx={{ mb: 4, textAlign: "center", maxWidth: 400 }}
          >
            Track your workouts, analyze performance, and get AI-powered
            recommendations.
          </Typography>

          <Button
            variant="contained"
            onClick={()=>{
              logIn();
            }}
            sx={{
              px: 4,
              py: 1.5,
              borderRadius: 3,
              fontWeight: 600,
              textTransform: "none",
              background:
                "linear-gradient(135deg, #1976d2, #42a5f5)",
              '&:hover': {
                transform: "translateY(-2px)"
              }
            }}
          >
            🔐 Login to Continue
          </Button>
        </Box>
      ) : (
        // 🔹 Dashboard
        <Box sx={{ p: 3 }}>

          {/* Top Bar */}
          <Box
            display="flex"
            justifyContent="space-between"
            alignItems="center"
            mb={3}
          >
            <Typography variant="h6" fontWeight={600}>
              🚀 Fitness Dashboard
            </Typography>

            <Button
              variant="outlined"
              color="error"
              onClick={()=>{
                logOut();
              }}
              sx={{
                textTransform: "none",
                borderRadius: 2
              }}
            >
              Logout
            </Button>
          </Box>

          {/* Routes */}
          <Routes>
            <Route path="/" element={<Navigate to="/activities" />} />
            <Route path="/activities" element={<ActivitiesPage />} />
            <Route path="/activities/:id" element={<ActivityDetail />} />
          </Routes>
        </Box>
      )}
    </Router>
  );
}

export default App;