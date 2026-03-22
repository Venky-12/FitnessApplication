import {
  Box,
  Button,
  FormControl,
  InputLabel,
  MenuItem,
  Select,
  TextField,
  Typography,
  Stack,
  Alert,
  Paper,
  CircularProgress
} from '@mui/material';
import React, { useState } from 'react';
import { addActivity } from '../services/api';

const ActivityForm = ({ onActivitiesAdded }) => {
  const [activity, setActivity] = useState({
    type: "RUNNING",
    duration: '',
    caloriesBurned: '',
    additionalMetrics: {}
  });

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  // 🔹 Input handler
  const handleChange = (field) => (e) => {
    setActivity({
      ...activity,
      [field]: e.target.value
    });
  };

  // 🔹 Validation
  const validate = () => {
    if (!activity.duration || !activity.caloriesBurned) {
      return "All fields are required";
    }
    if (activity.duration <= 0) {
      return "Duration must be greater than 0";
    }
    if (activity.caloriesBurned < 0) {
      return "Calories cannot be negative";
    }
    return null;
  };

  // 🔹 Submit
  const handleSubmit = async (e) => {
    e.preventDefault();

    const validationError = validate();
    if (validationError) {
      setError(validationError);
      return;
    }

    try {
      setLoading(true);
      setError('');
      setSuccess('');

      await addActivity(activity);

      setSuccess("Activity added successfully 🎉");

      onActivitiesAdded?.(); // safe call

      setActivity({
        type: "RUNNING",
        duration: '',
        caloriesBurned: '',
        additionalMetrics: {}
      });

    } catch (err) {
      console.error(err);
      setError("Failed to add activity. Try again.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <Paper
      elevation={3}
      sx={{
        p: 4,
        mb: 4,
        borderRadius: 3,
        maxWidth: 600,
        mx: 'auto'
      }}
    >
      {/* 🔹 Header */}
      <Typography variant="h5" fontWeight={600} gutterBottom>
        ➕ Add Activity
      </Typography>

      <Typography variant="body2" color="text.secondary" mb={2}>
        Track your workout and get AI-powered insights
      </Typography>

      {/* 🔹 Form */}
      <Box component="form" onSubmit={handleSubmit}>
        <Stack spacing={2}>

          {/* Activity Type */}
          <FormControl fullWidth>
            <InputLabel>Activity Type</InputLabel>
            <Select
              value={activity.type}
              label="Activity Type"
              onChange={handleChange('type')}
            >
              <MenuItem value="RUNNING">🏃 Running</MenuItem>
              <MenuItem value="WALKING">🚶 Walking</MenuItem>
              <MenuItem value="CYCLING">🚴 Cycling</MenuItem>
            </Select>
          </FormControl>

          {/* Duration */}
          <TextField
            label="Duration (minutes)"
            type="number"
            value={activity.duration}
            onChange={handleChange('duration')}
            fullWidth
            inputProps={{ min: 1 }}
          />

          {/* Calories */}
          <TextField
            label="Calories burned"
            type="number"
            value={activity.caloriesBurned}
            onChange={handleChange('caloriesBurned')}
            fullWidth
            inputProps={{ min: 0 }}
          />

          {/* Feedback */}
          {error && <Alert severity="error">{error}</Alert>}
          {success && <Alert severity="success">{success}</Alert>}

          {/* Submit */}
          <Button
            type="submit"
            variant="contained"
            size="large"
            disabled={loading}
            sx={{
              mt: 1,
              height: 48,
              fontWeight: 600
            }}
          >
            {loading ? (
              <CircularProgress size={24} color="inherit" />
            ) : (
              "Add Activity"
            )}
          </Button>

        </Stack>
      </Box>
    </Paper>
  );
};

export default ActivityForm;