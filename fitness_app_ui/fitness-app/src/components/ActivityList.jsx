import React, { useState, useEffect } from 'react';
import {
  Card,
  CardContent,
  Grid,
  Typography,
  Box,
  Chip,
  CircularProgress,
  Stack
} from '@mui/material';
import { useNavigate } from 'react-router-dom';
import { getActivities } from '../services/api';

const ActivityList = () => {
  const [activities, setActivities] = useState([]);
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();

  const fetchActivities = async () => {
    try {
      setLoading(true);
      const response = await getActivities();
      setActivities(response.data);
    } catch (error) {
      console.error(error);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchActivities();
  }, []);

  // 🔹 Loading state
  if (loading) {
    return (
      <Box display="flex" justifyContent="center" mt={4}>
        <CircularProgress />
      </Box>
    );
  }

  // 🔹 Empty state
  if (!activities.length) {
    return (
      <Typography align="center" sx={{ mt: 4 }} color="text.secondary">
        No activities found. Start by adding one 🚀
      </Typography>
    );
  }

  return (
    <Grid container spacing={3}>
      {activities.map((activity) => (
        <Grid item xs={12} sm={6} md={4} key={activity.id}>
          
          <Card
            onClick={() => navigate(`/activities/${activity.id}`)}
            sx={{
              cursor: 'pointer',
              borderRadius: 3,
              boxShadow: 3,
              transition: 'all 0.3s ease',
              '&:hover': {
                transform: 'translateY(-6px)',
                boxShadow: 6
              }
            }}
          >
            <CardContent>

              {/* Header */}
              <Typography variant="h6" fontWeight={600} gutterBottom>
                {activity.type}
              </Typography>

              {/* Info */}
              <Stack spacing={1}>

                <Typography variant="body2" color="text.secondary">
                  Duration: <strong>{activity.duration} mins</strong>
                </Typography>

                <Typography variant="body2" color="text.secondary">
                  Calories: <strong>{activity.caloriesBurned}</strong>
                </Typography>

                {/* Optional tag */}
                <Chip
                  label="View Details"
                  size="small"
                  color="primary"
                  sx={{ mt: 1, width: 'fit-content' }}
                />

              </Stack>

            </CardContent>
          </Card>

        </Grid>
      ))}
    </Grid>
  );
};

export default ActivityList;