import React from 'react';
import { Container, Typography, Grid, Card, CardContent, CardActionArea } from '@mui/material';
import { useNavigate } from 'react-router-dom';

const Home: React.FC = () => {
  const navigate = useNavigate();

  const features = [
    { title: 'Appointments', description: 'Schedule and manage your medical appointments', path: '/appointments' },
    { title: 'Medical Records', description: 'Access your medical history and documents', path: '/records' },
    { title: 'Prescriptions', description: 'View and manage your prescriptions', path: '/prescriptions' },
    { title: 'Lab Results', description: 'Check your laboratory test results', path: '/lab-results' },
  ];

  return (
    <Container maxWidth="lg" sx={{ mt: 4 }}>
      <Typography variant="h4" component="h1" gutterBottom>
        Welcome to Healthcare Portal
      </Typography>
      <Grid container spacing={3}>
        {features.map((feature) => (
          <Grid item xs={12} sm={6} md={3} key={feature.title}>
            <Card>
              <CardActionArea onClick={() => navigate(feature.path)}>
                <CardContent>
                  <Typography gutterBottom variant="h5" component="h2">
                    {feature.title}
                  </Typography>
                  <Typography variant="body2" color="text.secondary">
                    {feature.description}
                  </Typography>
                </CardContent>
              </CardActionArea>
            </Card>
          </Grid>
        ))}
      </Grid>
    </Container>
  );
};

export default Home;
