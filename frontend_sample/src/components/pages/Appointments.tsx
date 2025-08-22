import React from 'react';
import { Container, Typography, Paper, Button, Box } from '@mui/material';
import { DataGrid, GridColDef } from '@mui/x-data-grid';

const Appointments: React.FC = () => {
  const columns: GridColDef[] = [
    { field: 'date', headerName: 'Date', width: 130 },
    { field: 'time', headerName: 'Time', width: 130 },
    { field: 'doctor', headerName: 'Doctor', width: 200 },
    { field: 'department', headerName: 'Department', width: 200 },
    { field: 'status', headerName: 'Status', width: 130 },
  ];

  const rows = [
    { id: 1, date: '2025-08-22', time: '10:00 AM', doctor: 'Dr. Smith', department: 'Cardiology', status: 'Scheduled' },
    { id: 2, date: '2025-08-25', time: '2:30 PM', doctor: 'Dr. Johnson', department: 'Orthopedics', status: 'Pending' },
  ];

  return (
    <Container maxWidth="lg" sx={{ mt: 4 }}>
      <Box sx={{ display: 'flex', flexDirection: 'column', gap: 3 }}>
        <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <Typography variant="h4" component="h1">
            My Appointments
          </Typography>
          <Button variant="contained" color="primary">
            Book New Appointment
          </Button>
        </Box>
        <Paper sx={{ height: 400 }}>
          <DataGrid
            rows={rows}
            columns={columns}
            initialState={{
              pagination: {
                paginationModel: { pageSize: 5, page: 0 },
              },
            }}
            pageSizeOptions={[5]}
            checkboxSelection
            disableRowSelectionOnClick
          />
        </Paper>
      </Box>
    </Container>
  );
};

export default Appointments;
