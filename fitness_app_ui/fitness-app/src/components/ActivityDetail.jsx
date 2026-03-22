import React, { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { getActivityDetail } from '../services/api';
import {
  Box,
  Card,
  CardContent,
  Divider,
  Typography,
  Stack,
  Chip
} from '@mui/material';

const Section = ({ title, items }) => {
  if (!items || items.length === 0) return null;

  return (
    <>
      <Divider sx={{ my: 3 }} />
      <Typography variant="h6" sx={{ mb: 1, fontWeight: 600 }}>
        {title}
      </Typography>

      <Stack spacing={1}>
        {items.map((item, index) => (
          <Typography
            key={index}
            variant="body2"
            sx={{ pl: 1 }}
          >
            • {item}
          </Typography>
        ))}
      </Stack>
    </>
  );
};

const ActivityDetail = () => {
  const { id } = useParams();
  const [activity, setActivity] = useState(null);

  useEffect(() => {
    const fetchActivityDetail = async () => {
      try {
        const response = await getActivityDetail(id);
        setActivity(response.data);
      } catch (error) {
        console.error(error);
      }
    };

    fetchActivityDetail();
  }, [id]);

  if (!activity) {
    return (
      <Typography align="center" sx={{ mt: 6 }}>
        Loading...
      </Typography>
    );
  }

  return (
    <Box sx={{ maxWidth: 900, mx: 'auto', p: 3 }}>

      {/* 🔹 Activity Header */}
      <Card sx={{ mb: 3, borderRadius: 3, boxShadow: 4 }}>
        <CardContent>
          <Typography variant="h5" gutterBottom>
            🏋️ Activity Overview
          </Typography>

          <Stack direction="row" spacing={2} flexWrap="wrap">
            <Chip label={`Type: ${activity.activityType}`} color="primary" />
            <Chip label={`Calories: ${activity.caloriesBurned}`} color="secondary" />
          </Stack>

          <Typography sx={{ mt: 2 }} color="text.secondary">
            {new Date(activity.createdAt).toLocaleString()}
          </Typography>
        </CardContent>
      </Card>

      {/* 🔹 AI Analysis */}
      <Card sx={{ borderRadius: 3, boxShadow: 4 }}>
        <CardContent>

          <Typography variant="h5" gutterBottom>
            🤖 AI Insights
          </Typography>

          {/* Analysis */}
          <Typography
            variant="body1"
            sx={{
              whiteSpace: 'pre-line',
              lineHeight: 1.7,
              mt: 1
            }}
          >
            {activity.recommendation}
          </Typography>

          {/* Sections */}
          <Section title="💡 Improvements" items={activity.improvements} />
          <Section title="🚀 Suggestions" items={activity.suggestions} />
          <Section title="🛡️ Safety Guidelines" items={activity.safety} />

        </CardContent>
      </Card>
    </Box>
  );
};

export default ActivityDetail;